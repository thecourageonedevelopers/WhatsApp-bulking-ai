package com.covwhatsapp.platform.ai.model;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AgentResponse {
    private final String response;
    private final AgentType agentType;
    private final boolean handoff;
    private final String toolResult;
}
