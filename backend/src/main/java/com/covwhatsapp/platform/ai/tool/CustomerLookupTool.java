package com.covwhatsapp.platform.ai.tool;

import com.covwhatsapp.platform.ai.model.AgentExecutionContext;
import com.covwhatsapp.platform.customer.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerLookupTool implements Tool {

    private final CustomerRepository customerRepository;

    @Override
    public String name() {
        return "lookup_customer";
    }

    @Override
    public String execute(AgentExecutionContext context, String input) {
        if (context.getCustomerId() == null) return "No customer ID in context";
        return customerRepository.findById(context.getCustomerId())
                .map(c -> String.format("Customer: %s | Phone: %s | Email: %s | Status: %s",
                        c.getName() != null ? c.getName() : "Unknown",
                        c.getPhoneNumber() != null ? c.getPhoneNumber() : "N/A",
                        c.getEmail() != null ? c.getEmail() : "N/A",
                        c.getStatus() != null ? c.getStatus() : "active"))
                .orElse("Customer not found");
    }
}
