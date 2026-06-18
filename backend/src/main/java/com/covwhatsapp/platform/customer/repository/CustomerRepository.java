package com.covwhatsapp.platform.customer.repository;

import com.covwhatsapp.platform.customer.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, UUID> {
    Optional<Customer> findByWhatsappIdAndTenantId(String whatsappId, UUID tenantId);
    Optional<Customer> findByPhoneNumberAndTenantId(String phoneNumber, UUID tenantId);
    Page<Customer> findAllByTenantId(UUID tenantId, Pageable pageable);
    boolean existsByWhatsappIdAndTenantId(String whatsappId, UUID tenantId);

    @Query("""
            SELECT c FROM Customer c
            WHERE c.tenantId = :tenantId
            AND (:search IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(c.email) LIKE LOWER(CONCAT('%', :search, '%'))
                OR c.phoneNumber LIKE CONCAT('%', :search, '%'))
            """)
    Page<Customer> searchByTenantId(UUID tenantId, String search, Pageable pageable);
}
