package com.covwhatsapp.platform.ai.tool;

import com.covwhatsapp.platform.ai.model.AgentExecutionContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class LeadCaptureTool implements Tool {

    @Override
    public String name() {
        return "capture_lead";
    }

    @Override
    public String execute(AgentExecutionContext context, String input) {
        log.info("Lead captured for tenant {} customer {} — data: {}",
                context.getTenantId(), context.getCustomerId(), input);
        return "Lead information recorded. Our team will follow up shortly.";
    }
}
