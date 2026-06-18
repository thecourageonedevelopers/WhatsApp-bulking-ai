package com.covwhatsapp.platform.ai.model;

import com.covwhatsapp.platform.ai.entity.AiAgent;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Getter
@Builder
public class AgentExecutionContext {
    private final UUID tenantId;
    private final UUID customerId;
    private final UUID conversationId;
    private final String customerMessage;
    private final String memorySummary;
    private final List<Map<String, String>> messageHistory;
    private final String knowledgeContext;
    private final AiAgent agentConfig;
}
