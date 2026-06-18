package com.covwhatsapp.platform.conversation.repository;

import com.covwhatsapp.platform.conversation.entity.Conversation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, UUID> {
    Page<Conversation> findAllByTenantId(UUID tenantId, Pageable pageable);
    Page<Conversation> findAllByTenantIdAndStatus(UUID tenantId, String status, Pageable pageable);
    Page<Conversation> findAllByTenantIdAndAssignedTo(UUID tenantId, UUID assignedTo, Pageable pageable);
    Optional<Conversation> findByCustomerIdAndStatusAndTenantId(UUID customerId, String status, UUID tenantId);
    List<Conversation> findAllByCustomerIdAndTenantId(UUID customerId, UUID tenantId);

    @Query("""
            SELECT c FROM Conversation c
            WHERE c.tenantId = :tenantId
            AND (:status IS NULL OR c.status = :status)
            AND (:assignedTo IS NULL OR c.assignedTo = :assignedTo)
            ORDER BY c.lastMessageAt DESC NULLS LAST
            """)
    Page<Conversation> findFiltered(UUID tenantId, String status, UUID assignedTo, Pageable pageable);

    long countByTenantIdAndStatus(UUID tenantId, String status);
}
