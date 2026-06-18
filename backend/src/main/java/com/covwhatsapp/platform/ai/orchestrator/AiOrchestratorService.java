package com.covwhatsapp.platform.ai.orchestrator;

import com.covwhatsapp.platform.ai.agent.*;
import com.covwhatsapp.platform.ai.entity.AiAgent;
import com.covwhatsapp.platform.ai.memory.MemoryService;
import com.covwhatsapp.platform.ai.model.*;
import com.covwhatsapp.platform.ai.rag.KnowledgeContextService;
import com.covwhatsapp.platform.ai.repository.AiAgentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiOrchestratorService {

    private final RouterAgent routerAgent;
    private final SalesAgent salesAgent;
    private final SupportAgent supportAgent;
    private final BookingAgent bookingAgent;
    private final HumanHandoffAgent handoffAgent;

    private final MemoryService memoryService;
    private final KnowledgeContextService knowledgeContextService;
    private final AiAgentRepository agentRepository;

    public AgentResponse process(UUID conversationId, UUID customerId, UUID tenantId, String message) {
        List<Map<String, String>> history = memoryService.getHistory(conversationId);
        String memorySummary = buildSummary(history);
        String knowledgeContext = knowledgeContextService.getContext(message, tenantId);

        RoutingDecision decision = routerAgent.route(message);
        log.info("Routed conversation {} → {} (confidence={}, reason={})",
                conversationId, decision.getAgentType(), decision.getConfidence(), decision.getReason());

        if (decision.getConfidence() < 0.55 || decision.getAgentType() == AgentType.HUMAN_HANDOFF) {
            log.info("Low confidence or explicit handoff — escalating conversation {}", conversationId);
            return executeAgent(handoffAgent, buildContext(tenantId, customerId, conversationId,
                    message, memorySummary, history, knowledgeContext, AgentType.HUMAN_HANDOFF, tenantId));
        }

        AiAgent agentConfig = agentRepository
                .findFirstByTenantIdAndTypeAndIsActiveTrue(tenantId, decision.getAgentType().name())
                .orElseGet(() -> agentRepository.findAllByTenantIdAndIsActiveTrue(tenantId)
                        .stream().findFirst().orElse(null));

        AgentExecutionContext context = AgentExecutionContext.builder()
                .tenantId(tenantId)
                .customerId(customerId)
                .conversationId(conversationId)
                .customerMessage(message)
                .memorySummary(memorySummary)
                .messageHistory(history)
                .knowledgeContext(knowledgeContext)
                .agentConfig(agentConfig)
                .build();

        AgentResponse response = switch (decision.getAgentType()) {
            case SALES          -> salesAgent.execute(context);
            case BOOKING        -> bookingAgent.execute(context);
            case HUMAN_HANDOFF  -> handoffAgent.execute(context);
            default             -> supportAgent.execute(context);
        };

        memoryService.append(conversationId, "user", message);
        memoryService.append(conversationId, "assistant", response.getResponse());

        return response;
    }

    private AgentResponse executeAgent(BaseAgent agent, AgentExecutionContext context) {
        AgentResponse response = agent.execute(context);
        memoryService.append(context.getConversationId(), "user", context.getCustomerMessage());
        memoryService.append(context.getConversationId(), "assistant", response.getResponse());
        return response;
    }

    private AgentExecutionContext buildContext(UUID tenantId, UUID customerId, UUID conversationId,
                                               String message, String memorySummary,
                                               List<Map<String, String>> history, String knowledgeContext,
                                               AgentType type, UUID tid) {
        AiAgent cfg = agentRepository.findFirstByTenantIdAndTypeAndIsActiveTrue(tid, type.name()).orElse(null);
        return AgentExecutionContext.builder()
                .tenantId(tenantId).customerId(customerId).conversationId(conversationId)
                .customerMessage(message).memorySummary(memorySummary).messageHistory(history)
                .knowledgeContext(knowledgeContext).agentConfig(cfg).build();
    }

    private String buildSummary(List<Map<String, String>> history) {
        if (history.isEmpty()) return "";
        int start = Math.max(0, history.size() - 6);
        StringBuilder sb = new StringBuilder();
        for (Map<String, String> m : history.subList(start, history.size())) {
            sb.append(m.get("role")).append(": ").append(m.get("content")).append("\n");
        }
        return sb.toString();
    }
}
