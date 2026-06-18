package com.covwhatsapp.platform.ticket.repository;

import com.covwhatsapp.platform.ticket.entity.Ticket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, UUID> {
    Page<Ticket> findAllByTenantId(UUID tenantId, Pageable pageable);
    Page<Ticket> findAllByTenantIdAndStatus(UUID tenantId, String status, Pageable pageable);
    Page<Ticket> findAllByTenantIdAndAssignedTo(UUID tenantId, UUID assignedTo, Pageable pageable);
    long countByTenantIdAndStatus(UUID tenantId, String status);

    @Query("""
            SELECT t FROM Ticket t WHERE t.tenantId = :tenantId
            AND (:status IS NULL OR t.status = :status)
            AND (:priority IS NULL OR t.priority = :priority)
            ORDER BY t.createdAt DESC
            """)
    Page<Ticket> findFiltered(UUID tenantId, String status, String priority, Pageable pageable);
}
