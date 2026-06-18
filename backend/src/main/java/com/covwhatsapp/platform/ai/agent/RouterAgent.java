package com.covwhatsapp.platform.ai.agent;

import com.covwhatsapp.platform.ai.llm.LlmClient;
import com.covwhatsapp.platform.ai.model.AgentType;
import com.covwhatsapp.platform.ai.model.RoutingDecision;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class RouterAgent {

    private final LlmClient llmClient;
    private final ObjectMapper objectMapper;

    private static final String ROUTER_PROMPT = """
            Classify the customer's intent into exactly one category.

            Categories:
            - SALES: pricing, products, packages, purchase, upgrade, discount
            - SUPPORT: technical issues, bugs, troubleshooting, complaints, how-to
            - BOOKING: appointments, scheduling, reservations, availability, calendar
            - HUMAN_HANDOFF: angry customer, legal threats, complex escalation, billing dispute, explicit request for human

            Customer message: %s

            Respond with ONLY a JSON object: {"agent": "<CATEGORY>", "reason": "<one sentence>", "confidence": <0.0-1.0>}
            """;

    public RoutingDecision route(String message) {
        String prompt = ROUTER_PROMPT.formatted(message);
        String raw = llmClient.chat(prompt);

        try {
            Map<?, ?> parsed = objectMapper.readValue(raw, Map.class);
            AgentType type = AgentType.valueOf(String.valueOf(parsed.get("agent")).trim().toUpperCase());
            Object reasonObj = parsed.get("reason");
            String reason = reasonObj != null ? String.valueOf(reasonObj) : "";
            double confidence = parsed.get("confidence") instanceof Number n ? n.doubleValue() : 0.8;
            return RoutingDecision.builder().agentType(type).reason(reason).confidence(confidence).build();
        } catch (Exception e) {
            log.warn("Router parsing failed (raw='{}'), defaulting to SUPPORT: {}", raw, e.getMessage());
            return RoutingDecision.builder().agentType(AgentType.SUPPORT).reason("fallback").confidence(0.5).build();
        }
    }
}
