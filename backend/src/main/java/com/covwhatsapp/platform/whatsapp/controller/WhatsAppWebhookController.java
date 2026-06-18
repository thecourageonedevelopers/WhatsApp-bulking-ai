package com.covwhatsapp.platform.whatsapp.controller;

import com.covwhatsapp.platform.whatsapp.dto.WebhookPayload;
import com.covwhatsapp.platform.whatsapp.service.WhatsAppWebhookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/webhook/whatsapp")
@RequiredArgsConstructor
public class WhatsAppWebhookController {

    private final WhatsAppWebhookService webhookService;
    private final ObjectMapper objectMapper;

    @GetMapping
    public ResponseEntity<String> verify(
            @RequestParam("hub.mode") String mode,
            @RequestParam("hub.verify_token") String token,
            @RequestParam("hub.challenge") String challenge) {
        return webhookService.verify(mode, token, challenge);
    }

    @PostMapping
    public ResponseEntity<String> receive(
            @RequestHeader(value = "X-Hub-Signature-256", required = false) String signature,
            @RequestBody String rawBody) {

        if (!webhookService.validateSignature(rawBody, signature)) {
            log.warn("Rejected webhook: invalid HMAC signature");
            return ResponseEntity.status(403).body("Forbidden");
        }

        try {
            WebhookPayload payload = objectMapper.readValue(rawBody, WebhookPayload.class);
            if ("whatsapp_business_account".equals(payload.getObject())) {
                webhookService.processWebhook(payload);
            }
        } catch (Exception e) {
            log.error("Failed to parse webhook payload: {}", e.getMessage());
        }

        return ResponseEntity.ok("EVENT_RECEIVED");
    }
}
