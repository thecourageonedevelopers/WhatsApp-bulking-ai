package com.covwhatsapp.platform.whatsapp.service;

import com.covwhatsapp.platform.whatsapp.client.WhatsAppCloudApiClient;
import com.covwhatsapp.platform.whatsapp.repository.WhatsAppAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class WhatsAppTemplateService {

    private final WhatsAppCloudApiClient apiClient;
    private final WhatsAppAccountRepository accountRepository;

    public void send(UUID tenantId, String to, String templateName) {
        send(tenantId, to, templateName, "en_US", null);
    }

    public void send(UUID tenantId, String to, String templateName,
                     String languageCode, List<Map<String, Object>> components) {
        var account = accountRepository.findFirstByTenantIdAndStatus(tenantId, "active")
                .orElseThrow(() -> new IllegalStateException(
                        "No active WhatsApp account for tenant " + tenantId));

        apiClient.sendTemplate(
                account.getPhoneNumberId(),
                account.getAccessToken(),
                to,
                templateName,
                languageCode,
                components
        );
        log.info("Template '{}' sent to {} for tenant {}", templateName, to, tenantId);
    }
}
