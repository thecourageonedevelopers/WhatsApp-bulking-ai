package com.covwhatsapp.platform.ai.llm;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class OpenAiClient implements LlmClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${openai.api-key:}")
    private String apiKey;

    @Value("${openai.base-url:https://api.openai.com/v1}")
    private String baseUrl;

    @Value("${openai.model:gpt-4o-mini}")
    private String defaultModel;

    @Value("${openai.max-tokens:2048}")
    private int defaultMaxTokens;

    @Value("${openai.temperature:0.7}")
    private double defaultTemperature;

    private static final String FALLBACK = "I apologize, I'm unable to process your request right now. Please try again shortly.";

    public OpenAiClient(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }

    @Override
    public String chat(String prompt) {
        return chat(null, List.of(), prompt, defaultModel, defaultMaxTokens, defaultTemperature);
    }

    @Override
    public String chat(String systemPrompt, List<Map<String, String>> history, String userMessage) {
        return chat(systemPrompt, history, userMessage, defaultModel, defaultMaxTokens, defaultTemperature);
    }

    @Override
    public String chat(String systemPrompt, List<Map<String, String>> history, String userMessage,
                       String model, int maxTokens, double temperature) {
        if (apiKey == null || apiKey.isBlank()) {
            log.warn("OpenAI API key not configured — returning fallback response");
            return FALLBACK;
        }

        List<Map<String, Object>> messages = buildMessages(systemPrompt, history, userMessage);
        Map<String, Object> body = Map.of(
                "model", model != null ? model : defaultModel,
                "messages", messages,
                "max_tokens", maxTokens,
                "temperature", temperature
        );

        try {
            Map<?, ?> response = webClientBuilder.build()
                    .post()
                    .uri(baseUrl + "/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (response != null && response.get("choices") instanceof List<?> choices && !choices.isEmpty()) {
                Map<?, ?> choice = (Map<?, ?>) choices.get(0);
                Map<?, ?> message = (Map<?, ?>) choice.get("message");
                return String.valueOf(message.get("content")).trim();
            }
        } catch (Exception e) {
            log.error("LLM API call failed: {}", e.getMessage());
        }
        return FALLBACK;
    }

    private List<Map<String, Object>> buildMessages(String systemPrompt,
                                                     List<Map<String, String>> history,
                                                     String userMessage) {
        List<Map<String, Object>> messages = new ArrayList<>();
        if (systemPrompt != null && !systemPrompt.isBlank()) {
            messages.add(Map.of("role", "system", "content", systemPrompt));
        }
        if (history != null) {
            history.forEach(h -> messages.add(Map.of("role", h.get("role"), "content", h.get("content"))));
        }
        if (userMessage != null) {
            messages.add(Map.of("role", "user", "content", userMessage));
        }
        return messages;
    }
}
