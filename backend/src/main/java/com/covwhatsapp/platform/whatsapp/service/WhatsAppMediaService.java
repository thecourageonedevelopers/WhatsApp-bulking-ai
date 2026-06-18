package com.covwhatsapp.platform.whatsapp.service;

import com.covwhatsapp.platform.whatsapp.client.WhatsAppCloudApiClient;
import com.covwhatsapp.platform.whatsapp.repository.WhatsAppAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class WhatsAppMediaService {

    private final WhatsAppCloudApiClient apiClient;
    private final WhatsAppAccountRepository accountRepository;

    public void sendImage(UUID tenantId, String to, String imageUrl, String caption) {
        var account = accountRepository.findFirstByTenantIdAndStatus(tenantId, "active")
                .orElseThrow(() -> new IllegalStateException(
                        "No active WhatsApp account for tenant " + tenantId));

        apiClient.sendImage(account.getPhoneNumberId(), account.getAccessToken(), to, imageUrl, caption);
        log.info("Image sent to {} for tenant {}", to, tenantId);
    }

    public void sendDocument(UUID tenantId, String to, String documentUrl,
                              String filename, String caption) {
        var account = accountRepository.findFirstByTenantIdAndStatus(tenantId, "active")
                .orElseThrow(() -> new IllegalStateException(
                        "No active WhatsApp account for tenant " + tenantId));

        apiClient.sendDocument(account.getPhoneNumberId(), account.getAccessToken(),
                to, documentUrl, filename, caption);
        log.info("Document '{}' sent to {} for tenant {}", filename, to, tenantId);
    }
}
