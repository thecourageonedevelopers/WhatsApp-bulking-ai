package com.covwhatsapp.platform.analytics.repository;

import com.covwhatsapp.platform.analytics.entity.AnalyticsEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
public interface AnalyticsEventRepository extends JpaRepository<AnalyticsEvent, UUID> {

    @Query("""
            SELECT ae.eventType as eventType, COUNT(ae) as count
            FROM AnalyticsEvent ae
            WHERE ae.tenantId = :tenantId
            AND ae.occurredAt BETWEEN :from AND :to
            GROUP BY ae.eventType
            ORDER BY count DESC
            """)
    List<Object[]> countByEventType(UUID tenantId, Instant from, Instant to);

    @Query(value = """
            SELECT DATE_TRUNC('day', occurred_at) as day, COUNT(*) as count
            FROM analytics_events
            WHERE tenant_id = :tenantId
            AND event_type = :eventType
            AND occurred_at BETWEEN :from AND :to
            GROUP BY day
            ORDER BY day
            """, nativeQuery = true)
    List<Object[]> dailyCountByEventType(UUID tenantId, String eventType, Instant from, Instant to);

    long countByTenantIdAndEventTypeAndOccurredAtBetween(
            UUID tenantId, String eventType, Instant from, Instant to
    );
}
