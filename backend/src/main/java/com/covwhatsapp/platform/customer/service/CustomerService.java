package com.covwhatsapp.platform.customer.service;

import com.covwhatsapp.platform.common.dto.PageResponse;
import com.covwhatsapp.platform.common.exception.BusinessException;
import com.covwhatsapp.platform.common.util.SecurityUtils;
import com.covwhatsapp.platform.customer.entity.Customer;
import com.covwhatsapp.platform.customer.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    public PageResponse<Customer> findAll(String search, Pageable pageable) {
        UUID tenantId = SecurityUtils.requireCurrentTenantId();
        var page = search != null && !search.isBlank()
                ? customerRepository.searchByTenantId(tenantId, search, pageable)
                : customerRepository.findAllByTenantId(tenantId, pageable);
        return PageResponse.from(page);
    }

    public Customer findById(UUID id) {
        UUID tenantId = SecurityUtils.requireCurrentTenantId();
        return customerRepository.findById(id)
                .filter(c -> c.getTenantId().equals(tenantId))
                .orElseThrow(() -> BusinessException.notFound("Customer"));
    }

    @Transactional
    public Customer findOrCreateByWhatsAppId(String whatsappId, String phoneNumber, String name, UUID tenantId) {
        return customerRepository.findByWhatsappIdAndTenantId(whatsappId, tenantId)
                .orElseGet(() -> customerRepository.save(Customer.builder()
                        .tenantId(tenantId)
                        .whatsappId(whatsappId)
                        .phoneNumber(phoneNumber)
                        .name(name)
                        .build()));
    }

    @Transactional
    public Customer create(Customer customer) {
        customer.setTenantId(SecurityUtils.requireCurrentTenantId());
        return customerRepository.save(customer);
    }

    @Transactional
    public Customer update(UUID id, Customer patch) {
        Customer existing = findById(id);
        if (patch.getName() != null) existing.setName(patch.getName());
        if (patch.getEmail() != null) existing.setEmail(patch.getEmail());
        if (patch.getPhoneNumber() != null) existing.setPhoneNumber(patch.getPhoneNumber());
        if (patch.getNotes() != null) existing.setNotes(patch.getNotes());
        if (patch.getTags() != null) existing.setTags(patch.getTags());
        if (patch.getCustomFields() != null) existing.setCustomFields(patch.getCustomFields());
        return customerRepository.save(existing);
    }

    @Transactional
    public void delete(UUID id) {
        Customer customer = findById(id);
        customerRepository.delete(customer);
    }
}
