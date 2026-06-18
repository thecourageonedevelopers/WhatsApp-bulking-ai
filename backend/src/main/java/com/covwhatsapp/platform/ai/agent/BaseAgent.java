package com.covwhatsapp.platform.ai.agent;

import com.covwhatsapp.platform.ai.model.AgentExecutionContext;
import com.covwhatsapp.platform.ai.model.AgentResponse;

public interface BaseAgent {
    AgentResponse execute(AgentExecutionContext context);
}
