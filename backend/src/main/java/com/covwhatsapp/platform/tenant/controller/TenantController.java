package com.covwhatsapp.platform.tenant.controller;

import com.covwhatsapp.platform.common.dto.ApiResponse;
import com.covwhatsapp.platform.tenant.entity.Tenant;
import com.covwhatsapp.platform.tenant.service.TenantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/tenants")
@RequiredArgsConstructor
public class TenantController {

    private final TenantService tenantService;

    @GetMapping("/current")
    public ResponseEntity<ApiResponse<Tenant>> getCurrent() {
        return ResponseEntity.ok(ApiResponse.ok(tenantService.getCurrentTenant()));
    }

    @PatchMapping("/current/settings")
    @PreAuthorize("hasAuthority('settings:write')")
    public ResponseEntity<ApiResponse<Tenant>> updateSettings(@RequestBody Map<String, Object> settings) {
        return ResponseEntity.ok(ApiResponse.ok(tenantService.updateSettings(settings)));
    }

    @PatchMapping("/current")
    @PreAuthorize("hasAuthority('settings:write')")
    public ResponseEntity<ApiResponse<Tenant>> updateTenant(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String plan
    ) {
        return ResponseEntity.ok(ApiResponse.ok(tenantService.updateTenant(name, plan)));
    }
}
