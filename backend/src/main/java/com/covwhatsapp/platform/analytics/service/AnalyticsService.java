package com.covwhatsapp.platform.analytics.service;

import com.covwhatsapp.platform.analytics.entity.AnalyticsEvent;
import com.covwhatsapp.platform.analytics.repository.AnalyticsEventRepository;
import com.covwhatsapp.platform.common.util.SecurityUtils;
import com.covwhatsapp.platform.conversation.repository.ConversationRepository;
import com.covwhatsapp.platform.customer.repository.CustomerRepository;
import com.covwhatsapp.platform.ticket.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final AnalyticsEventRepository eventRepository;
    private final ConversationRepository conversationRepository;
    private final CustomerRepository customerRepository;
    private final TicketRepository ticketRepository;

    @Async
    public void track(UUID tenantId, String eventType, String entityType, UUID entityId,
                       UUID userId, UUID customerId, Map<String, Object> properties) {
        AnalyticsEvent event = AnalyticsEvent.builder()
                .tenantId(tenantId)
                .eventType(eventType)
                .entityType(entityType)
                .entityId(entityId)
                .userId(userId)
                .customerId(customerId)
                .properties(properties != null ? properties : Map.of())
                .build();
        eventRepository.save(event);
    }

    public Map<String, Object> getDashboardMetrics() {
        UUID tenantId = SecurityUtils.requireCurrentTenantId();
        Instant now = Instant.now();
        Instant thirtyDaysAgo = now.minus(30, ChronoUnit.DAYS);
        Instant sevenDaysAgo = now.minus(7, ChronoUnit.DAYS);

        long totalConversations = conversationRepository.countByTenantIdAndStatus(tenantId, "open");
        long resolvedConversations = conversationRepository.countByTenantIdAndStatus(tenantId, "resolved");
        long totalCustomers = customerRepository.findAllByTenantId(tenantId, null) != null
                ? customerRepository.findAllByTenantId(tenantId, org.springframework.data.domain.Pageable.unpaged()).getTotalElements()
                : 0;
        long openTickets = ticketRepository.countByTenantIdAndStatus(tenantId, "open");
        long resolvedTickets = ticketRepository.countByTenantIdAndStatus(tenantId, "resolved");

        long newConversations7d = eventRepository.countByTenantIdAndEventTypeAndOccurredAtBetween(
                tenantId, "conversation.created", sevenDaysAgo, now
        );
        long newMessages7d = eventRepository.countByTenantIdAndEventTypeAndOccurredAtBetween(
                tenantId, "message.received", sevenDaysAgo, now
        );

        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("openConversations", totalConversations);
        metrics.put("resolvedConversations", resolvedConversations);
        metrics.put("totalCustomers", totalCustomers);
        metrics.put("openTickets", openTickets);
        metrics.put("resolvedTickets", resolvedTickets);
        metrics.put("newConversations7d", newConversations7d);
        metrics.put("newMessages7d", newMessages7d);
        return metrics;
    }
}
