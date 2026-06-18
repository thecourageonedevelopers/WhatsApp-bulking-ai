package com.covwhatsapp.platform.whatsapp.service;

import com.covwhatsapp.platform.whatsapp.config.WhatsAppProperties;
import com.covwhatsapp.platform.whatsapp.dto.WebhookPayload;
import com.covwhatsapp.platform.whatsapp.event.IncomingMessageEvent;
import com.covwhatsapp.platform.whatsapp.event.MessageStatusEvent;
import com.covwhatsapp.platform.whatsapp.repository.WhatsAppAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HexFormat;

@Slf4j
@Service
@RequiredArgsConstructor
public class WhatsAppWebhookService {

    private static final String IDEMPOTENCY_PREFIX = "wa:msg:";
    private static final Duration IDEMPOTENCY_TTL = Duration.ofHours(24);

    private final WhatsAppProperties properties;
    private final WhatsAppAccountRepository accountRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final RedisTemplate<String, String> redisTemplate;

    public ResponseEntity<String> verify(String mode, String token, String challenge) {
        if ("subscribe".equals(mode) && properties.getVerifyToken().equals(token)) {
            log.info("WhatsApp webhook verified");
            return ResponseEntity.ok(challenge);
        }
        log.warn("WhatsApp webhook verification failed — token mismatch");
        return ResponseEntity.status(403).body("Forbidden");
    }

    public boolean validateSignature(String rawBody, String signatureHeader) {
        String secret = properties.getAppSecret();
        if (secret == null || secret.isBlank()) {
            log.warn("HMAC validation skipped — whatsapp.app-secret not configured");
            return true;
        }
        if (signatureHeader == null || !signatureHeader.startsWith("sha256=")) {
            log.warn("Missing or malformed X-Hub-Signature-256 header");
            return false;
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] hash = mac.doFinal(rawBody.getBytes(StandardCharsets.UTF_8));
            String expected = "sha256=" + HexFormat.of().formatHex(hash);
            boolean valid = expected.equals(signatureHeader);
            if (!valid) log.warn("Webhook HMAC signature mismatch");
            return valid;
        } catch (Exception e) {
            log.error("HMAC validation error: {}", e.getMessage());
            return false;
        }
    }

    public void processWebhook(WebhookPayload payload) {
        if (payload.getEntry() == null) return;
        for (var entry : payload.getEntry()) {
            if (entry.getChanges() == null) continue;
            for (var change : entry.getChanges()) {
                if (!"messages".equals(change.getField())) continue;
                processValue(change.getValue());
            }
        }
    }

    private void processValue(WebhookPayload.Value value) {
        if (value == null || value.getMetadata() == null) return;
        String phoneNumberId = value.getMetadata().getPhoneNumberId();

        if (value.getStatuses() != null) {
            value.getStatuses().forEach(s -> eventPublisher.publishEvent(
                    new MessageStatusEvent(s.getId(), s.getStatus(), s.getRecipientId(), parseLong(s.getTimestamp()))
            ));
            return;
        }

        if (value.getMessages() == null) return;

        var account = accountRepository.findByPhoneNumberId(phoneNumberId).orElse(null);
        if (account == null) {
            log.warn("Webhook for unknown phoneNumberId: {}", phoneNumberId);
            return;
        }

        for (var msg : value.getMessages()) {
            Boolean isNew = redisTemplate.opsForValue()
                    .setIfAbsent(IDEMPOTENCY_PREFIX + msg.getId(), "1", IDEMPOTENCY_TTL);
            if (Boolean.FALSE.equals(isNew)) {
                log.debug("Duplicate webhook message skipped: {}", msg.getId());
                continue;
            }

            eventPublisher.publishEvent(new IncomingMessageEvent(
                    msg.getFrom(),
                    extractSenderName(value, msg.getFrom()),
                    extractContent(msg),
                    msg.getId(),
                    msg.getType() != null ? msg.getType() : "text",
                    parseLong(msg.getTimestamp()),
                    phoneNumberId,
                    account.getTenantId()
            ));
        }
    }

    private String extractSenderName(WebhookPayload.Value value, String waId) {
        if (value.getContacts() == null) return waId;
        return value.getContacts().stream()
                .filter(c -> waId.equals(c.getWaId()))
                .findFirst()
                .map(c -> c.getProfile() != null ? c.getProfile().getName() : waId)
                .orElse(waId);
    }

    private String extractContent(WebhookPayload.WhatsAppMessage msg) {
        return switch (msg.getType() != null ? msg.getType() : "text") {
            case "text"     -> msg.getText() != null ? msg.getText().getBody() : "";
            case "image"    -> "[Image] " + (msg.getImage() != null && msg.getImage().getCaption() != null
                                    ? msg.getImage().getCaption() : "");
            case "audio"    -> "[Audio message]";
            case "document" -> "[Document] " + (msg.getDocument() != null && msg.getDocument().getFilename() != null
                                    ? msg.getDocument().getFilename() : "");
            default         -> "[" + msg.getType() + "]";
        };
    }

    private long parseLong(String value) {
        try { return value != null ? Long.parseLong(value) : 0L; }
        catch (NumberFormatException e) { return 0L; }
    }
}
