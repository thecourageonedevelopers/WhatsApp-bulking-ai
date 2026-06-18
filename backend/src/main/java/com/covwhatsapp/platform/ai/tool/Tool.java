package com.covwhatsapp.platform.ai.tool;

import com.covwhatsapp.platform.ai.model.AgentExecutionContext;

public interface Tool {
    String name();
    String execute(AgentExecutionContext context, String input);
}
