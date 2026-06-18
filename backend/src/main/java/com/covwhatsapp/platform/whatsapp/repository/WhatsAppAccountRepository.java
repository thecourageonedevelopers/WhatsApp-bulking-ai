package com.covwhatsapp.platform.whatsapp.repository;

import com.covwhatsapp.platform.whatsapp.entity.WhatsAppAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WhatsAppAccountRepository extends JpaRepository<WhatsAppAccount, UUID> {
    Optional<WhatsAppAccount> findByPhoneNumberId(String phoneNumberId);
    List<WhatsAppAccount> findAllByTenantId(UUID tenantId);
    Optional<WhatsAppAccount> findFirstByTenantIdAndStatus(UUID tenantId, String status);
}
