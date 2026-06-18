package com.covwhatsapp.platform.whatsapp.client;

import com.covwhatsapp.platform.whatsapp.config.WhatsAppProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class WhatsAppCloudApiClient {

    private final WebClient webClient;
    private final WhatsAppProperties properties;

    public WhatsAppCloudApiClient(WebClient.Builder builder, WhatsAppProperties properties) {
        this.properties = properties;
        this.webClient = builder.baseUrl(properties.getBaseUrl()).build();
    }

    @Retryable(maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void sendText(String phoneNumberId, String accessToken, String to, String text) {
        post(phoneNumberId, accessToken, Map.of(
                "messaging_product", "whatsapp",
                "recipient_type", "individual",
                "to", to,
                "type", "text",
                "text", Map.of("preview_url", false, "body", text)
        ));
    }

    @Retryable(maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void sendTemplate(String phoneNumberId, String accessToken, String to,
                              String templateName, String languageCode,
                              List<Map<String, Object>> components) {
        Map<String, Object> template = (components != null && !components.isEmpty())
                ? Map.of("name", templateName, "language", Map.of("code", languageCode), "components", components)
                : Map.of("name", templateName, "language", Map.of("code", languageCode));

        post(phoneNumberId, accessToken, Map.of(
                "messaging_product", "whatsapp",
                "to", to,
                "type", "template",
                "template", template
        ));
    }

    @Retryable(maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void sendImage(String phoneNumberId, String accessToken, String to,
                           String imageUrl, String caption) {
        post(phoneNumberId, accessToken, Map.of(
                "messaging_product", "whatsapp",
                "to", to,
                "type", "image",
                "image", Map.of("link", imageUrl, "caption", caption != null ? caption : "")
        ));
    }

    @Retryable(maxAttempts = 3, backoff = @Backoff(delay = 1000, multiplier = 2))
    public void sendDocument(String phoneNumberId, String accessToken, String to,
                              String documentUrl, String filename, String caption) {
        post(phoneNumberId, accessToken, Map.of(
                "messaging_product", "whatsapp",
                "to", to,
                "type", "document",
                "document", Map.of(
                        "link", documentUrl,
                        "filename", filename != null ? filename : "document",
                        "caption", caption != null ? caption : ""
                )
        ));
    }

    public void markAsRead(String phoneNumberId, String accessToken, String messageId) {
        post(phoneNumberId, accessToken, Map.of(
                "messaging_product", "whatsapp",
                "status", "read",
                "message_id", messageId
        ));
    }

    private void post(String phoneNumberId, String accessToken, Map<String, Object> payload) {
        String path = String.format("/%s/%s/messages", properties.getApiVersion(), phoneNumberId);
        webClient.post()
                .uri(path)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(payload)
                .retrieve()
                .bodyToMono(String.class)
                .doOnSuccess(r -> log.debug("WhatsApp API success for {}", phoneNumberId))
                .doOnError(WebClientResponseException.class, e ->
                        log.error("WhatsApp API {} {}: {}", e.getStatusCode(), phoneNumberId, e.getResponseBodyAsString()))
                .block();
    }
}
