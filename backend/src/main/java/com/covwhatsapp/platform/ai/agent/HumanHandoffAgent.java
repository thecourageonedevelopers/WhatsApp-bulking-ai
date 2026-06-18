package com.covwhatsapp.platform.ai.agent;

import com.covwhatsapp.platform.ai.model.AgentExecutionContext;
import com.covwhatsapp.platform.ai.model.AgentResponse;
import com.covwhatsapp.platform.ai.model.AgentType;
import org.springframework.stereotype.Service;

@Service
public class HumanHandoffAgent implements BaseAgent {

    private static final String HANDOFF_MESSAGE = """
            I understand this requires special attention. I'm connecting you with one of our \
            specialists who will be able to help you directly. \
            Please hold on for a moment — a team member will join this conversation shortly.
            """;

    @Override
    public AgentResponse execute(AgentExecutionContext context) {
        return AgentResponse.builder()
                .response(HANDOFF_MESSAGE.strip())
                .agentType(AgentType.HUMAN_HANDOFF)
                .handoff(true)
                .build();
    }
}
