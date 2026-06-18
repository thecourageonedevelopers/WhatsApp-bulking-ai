package com.covwhatsapp.platform.ai.llm;

import java.util.List;
import java.util.Map;

public interface LlmClient {

    String chat(String prompt);

    String chat(String systemPrompt, List<Map<String, String>> history, String userMessage);

    String chat(String systemPrompt, List<Map<String, String>> history, String userMessage,
                String model, int maxTokens, double temperature);
}
