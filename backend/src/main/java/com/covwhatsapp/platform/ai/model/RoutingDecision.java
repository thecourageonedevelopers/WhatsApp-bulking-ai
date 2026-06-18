package com.covwhatsapp.platform.ai.model;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RoutingDecision {
    private final AgentType agentType;
    private final String reason;
    private final double confidence;
}
