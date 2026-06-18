package com.covwhatsapp.platform.ai.agent;

import com.covwhatsapp.platform.ai.llm.LlmClient;
import com.covwhatsapp.platform.ai.model.AgentExecutionContext;
import com.covwhatsapp.platform.ai.model.AgentResponse;
import com.covwhatsapp.platform.ai.model.AgentType;
import com.covwhatsapp.platform.ai.tool.CalendarTool;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BookingAgent implements BaseAgent {

    private final LlmClient llmClient;
    private final CalendarTool calendarTool;

    private static final String SYSTEM_PROMPT = """
            You are a booking assistant. Help the customer schedule an appointment or make a reservation.
            Collect: preferred date/time, service type, and contact details.
            Confirm the booking clearly and provide a reference number.

            Available slots from the calendar:
            %s
            """;

    @Override
    public AgentResponse execute(AgentExecutionContext context) {
        String slots = calendarTool.execute(context, "find_slots");
        String systemPrompt = SYSTEM_PROMPT.formatted(slots);

        String response = llmClient.chat(systemPrompt, context.getMessageHistory(),
                context.getCustomerMessage());

        return AgentResponse.builder()
                .response(response)
                .agentType(AgentType.BOOKING)
                .build();
    }
}
