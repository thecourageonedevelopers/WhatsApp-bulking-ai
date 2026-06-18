package com.covwhatsapp.platform.tenant.service;

import com.covwhatsapp.platform.common.exception.BusinessException;
import com.covwhatsapp.platform.common.util.SecurityUtils;
import com.covwhatsapp.platform.tenant.entity.Tenant;
import com.covwhatsapp.platform.tenant.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TenantService {

    private final TenantRepository tenantRepository;

    public Tenant getCurrentTenant() {
        UUID tenantId = SecurityUtils.requireCurrentTenantId();
        return tenantRepository.findById(tenantId)
                .orElseThrow(() -> BusinessException.notFound("Tenant"));
    }

    @Transactional
    public Tenant updateSettings(Map<String, Object> settings) {
        Tenant tenant = getCurrentTenant();
        tenant.setSettings(settings);
        return tenantRepository.save(tenant);
    }

    @Transactional
    public Tenant updateTenant(String name, String plan) {
        Tenant tenant = getCurrentTenant();
        if (name != null) tenant.setName(name);
        if (plan != null) tenant.setPlan(plan);
        return tenantRepository.save(tenant);
    }
}
