package com.covwhatsapp.platform.common.util;

import com.covwhatsapp.platform.auth.entity.User;
import com.covwhatsapp.platform.common.tenant.TenantContext;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;
import java.util.UUID;

public final class SecurityUtils {

    private SecurityUtils() {}

    public static Optional<User> getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof User user) {
            return Optional.of(user);
        }
        return Optional.empty();
    }

    public static UUID requireCurrentUserId() {
        return getCurrentUser()
                .map(User::getId)
                .orElseThrow(() -> new IllegalStateException("No authenticated user"));
    }

    public static UUID requireCurrentTenantId() {
        UUID tenantId = TenantContext.getCurrentTenant();
        if (tenantId == null) {
            return getCurrentUser()
                    .map(User::getTenantId)
                    .orElseThrow(() -> new IllegalStateException("No tenant in context"));
        }
        return tenantId;
    }
}
