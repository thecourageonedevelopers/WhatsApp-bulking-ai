package com.covwhatsapp.platform.ai.agent;

import com.covwhatsapp.platform.ai.llm.LlmClient;
import com.covwhatsapp.platform.ai.model.AgentExecutionContext;
import com.covwhatsapp.platform.ai.model.AgentResponse;
import com.covwhatsapp.platform.ai.model.AgentType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SupportAgent implements BaseAgent {

    private final LlmClient llmClient;

    private static final String DEFAULT_PROMPT = """
            You are a knowledgeable customer support specialist. Your role is to:
            - Answer technical questions clearly and accurately
            - Troubleshoot issues step by step
            - Provide solutions from the knowledge base when available
            - Create support tickets for unresolved issues
            - Be empathetic, patient, and solution-focused

            If you cannot resolve the issue, let the customer know you'll escalate to a human agent.

            %s
            """;

    @Override
    public AgentResponse execute(AgentExecutionContext context) {
        String systemPrompt = context.getAgentConfig() != null
                && context.getAgentConfig().getSystemPrompt() != null
                ? context.getAgentConfig().getSystemPrompt()
                : buildSystemPrompt(context);

        String model = resolveModel(context);
        int maxTokens = resolveMaxTokens(context);
        double temperature = resolveTemperature(context);

        String response = llmClient.chat(systemPrompt, context.getMessageHistory(),
                context.getCustomerMessage(), model, maxTokens, temperature);

        return AgentResponse.builder()
                .response(response)
                .agentType(AgentType.SUPPORT)
                .build();
    }

    private String buildSystemPrompt(AgentExecutionContext context) {
        StringBuilder extras = new StringBuilder();
        if (context.getKnowledgeContext() != null && !context.getKnowledgeContext().isBlank()) {
            extras.append("\n\nKnowledge base:\n").append(context.getKnowledgeContext());
        }
        return DEFAULT_PROMPT.formatted(extras.toString());
    }

    private String resolveModel(AgentExecutionContext ctx) {
        return ctx.getAgentConfig() != null && ctx.getAgentConfig().getModel() != null
                ? ctx.getAgentConfig().getModel() : null;
    }

    private int resolveMaxTokens(AgentExecutionContext ctx) {
        return ctx.getAgentConfig() != null && ctx.getAgentConfig().getMaxTokens() != null
                ? ctx.getAgentConfig().getMaxTokens() : 1024;
    }

    private double resolveTemperature(AgentExecutionContext ctx) {
        return ctx.getAgentConfig() != null && ctx.getAgentConfig().getTemperature() != null
                ? ctx.getAgentConfig().getTemperature().doubleValue() : 0.5;
    }
}
