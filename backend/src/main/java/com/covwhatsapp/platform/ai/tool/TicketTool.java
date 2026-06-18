package com.covwhatsapp.platform.ai.tool;

import com.covwhatsapp.platform.ai.model.AgentExecutionContext;
import com.covwhatsapp.platform.ticket.entity.Ticket;
import com.covwhatsapp.platform.ticket.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class TicketTool implements Tool {

    private final TicketRepository ticketRepository;

    @Override
    public String name() {
        return "create_ticket";
    }

    @Override
    public String execute(AgentExecutionContext context, String input) {
        try {
            Ticket ticket = Ticket.builder()
                    .tenantId(context.getTenantId())
                    .customerId(context.getCustomerId())
                    .conversationId(context.getConversationId())
                    .title(input != null && input.length() <= 250 ? input : "Support request")
                    .description(input)
                    .priority("medium")
                    .status("open")
                    .build();
            Ticket saved = ticketRepository.save(ticket);
            log.info("TicketTool created ticket {} for conversation {}", saved.getId(), context.getConversationId());
            return "Support ticket created (ID: " + saved.getId() + ")";
        } catch (Exception e) {
            log.error("TicketTool failed: {}", e.getMessage());
            return "Failed to create support ticket";
        }
    }
}
