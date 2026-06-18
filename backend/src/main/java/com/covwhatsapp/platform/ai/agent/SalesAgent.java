package com.covwhatsapp.platform.ai.agent;

import com.covwhatsapp.platform.ai.llm.LlmClient;
import com.covwhatsapp.platform.ai.model.AgentExecutionContext;
import com.covwhatsapp.platform.ai.model.AgentResponse;
import com.covwhatsapp.platform.ai.model.AgentType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SalesAgent implements BaseAgent {

    private final LlmClient llmClient;

    private static final String DEFAULT_PROMPT = """
            You are an expert sales assistant. Your goal is to help customers with:
            - Pricing and packages
            - Product information and benefits
            - Lead qualification and purchase guidance

            Be helpful, professional, and persuasive without being pushy.
            Ask qualifying questions naturally to understand their needs.
            Always aim to move the conversation toward a positive outcome.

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
                .agentType(AgentType.SALES)
                .build();
    }

    private String buildSystemPrompt(AgentExecutionContext context) {
        String knowledgeSection = context.getKnowledgeContext() != null && !context.getKnowledgeContext().isBlank()
                ? "\n\nRelevant product knowledge:\n" + context.getKnowledgeContext()
                : "";
        return DEFAULT_PROMPT.formatted(knowledgeSection);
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
                ? ctx.getAgentConfig().getTemperature().doubleValue() : 0.7;
    }
}
