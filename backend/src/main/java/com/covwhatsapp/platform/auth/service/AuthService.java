package com.covwhatsapp.platform.auth.service;

import com.covwhatsapp.platform.auth.dto.LoginRequest;
import com.covwhatsapp.platform.auth.dto.LoginResponse;
import com.covwhatsapp.platform.auth.dto.RegisterRequest;
import com.covwhatsapp.platform.auth.entity.Permission;
import com.covwhatsapp.platform.auth.entity.Role;
import com.covwhatsapp.platform.auth.entity.User;
import com.covwhatsapp.platform.auth.repository.PermissionRepository;
import com.covwhatsapp.platform.auth.repository.RoleRepository;
import com.covwhatsapp.platform.auth.repository.UserRepository;
import com.covwhatsapp.platform.common.exception.BusinessException;
import com.covwhatsapp.platform.common.security.JwtService;
import com.covwhatsapp.platform.tenant.entity.Tenant;
import com.covwhatsapp.platform.tenant.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final TenantRepository tenantRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    @Transactional
    public LoginResponse register(RegisterRequest request) {
        String slug = slugify(request.tenantSlug() != null ? request.tenantSlug() : request.tenantName());
        if (tenantRepository.existsBySlug(slug)) {
            throw BusinessException.conflict("Tenant slug already taken", "SLUG_TAKEN");
        }

        Tenant tenant = Tenant.builder()
                .name(request.tenantName())
                .slug(slug)
                .plan("starter")
                .status("active")
                .build();
        tenant = tenantRepository.save(tenant);

        List<Permission> allPermissions = permissionRepository.findAll();

        Role adminRole = Role.builder()
                .tenantId(tenant.getId())
                .name("ADMIN")
                .description("Tenant administrator")
                .isSystem(true)
                .build();
        adminRole = roleRepository.save(adminRole);
        adminRole.getPermissions().addAll(allPermissions);
        adminRole = roleRepository.saveAndFlush(adminRole);

        if (userRepository.existsByEmailAndTenantId(request.email(), tenant.getId())) {
            throw BusinessException.conflict("Email already registered", "EMAIL_TAKEN");
        }

        User user = User.builder()
                .tenantId(tenant.getId())
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .firstName(request.firstName())
                .lastName(request.lastName())
                .role(adminRole)
                .status("active")
                .build();
        user = userRepository.save(user);

        return buildLoginResponse(user);
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> BusinessException.notFound("User"));

        user.setLastLoginAt(Instant.now());
        userRepository.save(user);

        return buildLoginResponse(user);
    }

    public LoginResponse refreshToken(String refreshToken) {
        String email = jwtService.extractUsername(refreshToken);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> BusinessException.notFound("User"));
        return buildLoginResponse(user);
    }

    public void logout(String token) {
        jwtService.blacklistToken(token);
    }

    private LoginResponse buildLoginResponse(User user) {
        Map<String, Object> claims = Map.of(
                "tenantId", user.getTenantId().toString(),
                "role", user.getRole() != null ? user.getRole().getName() : "USER",
                "userId", user.getId().toString()
        );
        String accessToken = jwtService.generateToken(user, claims);
        String refreshToken = jwtService.generateRefreshToken(user);
        return LoginResponse.of(
                accessToken, refreshToken, jwtExpiration,
                user.getId(), user.getTenantId(),
                user.getEmail(), user.getFullName(),
                user.getRole() != null ? user.getRole().getName() : "USER"
        );
    }

    private String slugify(String input) {
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD);
        return Pattern.compile("[^\\w\\s-]").matcher(normalized).replaceAll("")
                .trim().toLowerCase().replaceAll("[\\s]+", "-");
    }
}
