package com.covwhatsapp.platform.ai.repository;

import com.covwhatsapp.platform.ai.entity.AiAgent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AiAgentRepository extends JpaRepository<AiAgent, UUID> {
    List<AiAgent> findAllByTenantIdAndIsActiveTrue(UUID tenantId);
    Optional<AiAgent> findFirstByTenantIdAndTypeAndIsActiveTrue(UUID tenantId, String type);
    List<AiAgent> findAllByTenantId(UUID tenantId);
}
