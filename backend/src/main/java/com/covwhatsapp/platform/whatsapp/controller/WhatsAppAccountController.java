package com.covwhatsapp.platform.whatsapp.controller;

import com.covwhatsapp.platform.common.dto.ApiResponse;
import com.covwhatsapp.platform.common.util.SecurityUtils;
import com.covwhatsapp.platform.whatsapp.entity.WhatsAppAccount;
import com.covwhatsapp.platform.whatsapp.repository.WhatsAppAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/whatsapp/accounts")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('settings:read')")
public class WhatsAppAccountController {

    private final WhatsAppAccountRepository accountRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<WhatsAppAccount>>> list() {
        UUID tenantId = SecurityUtils.requireCurrentTenantId();
        return ResponseEntity.ok(ApiResponse.ok(accountRepository.findAllByTenantId(tenantId)));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('settings:write')")
    public ResponseEntity<ApiResponse<WhatsAppAccount>> create(@RequestBody WhatsAppAccount account) {
        account.setTenantId(SecurityUtils.requireCurrentTenantId());
        account.setStatus("active");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(accountRepository.save(account)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('settings:write')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        UUID tenantId = SecurityUtils.requireCurrentTenantId();
        accountRepository.findById(id)
                .filter(a -> a.getTenantId().equals(tenantId))
                .ifPresent(accountRepository::delete);
        return ResponseEntity.ok(ApiResponse.ok("Account deleted", null));
    }
}
