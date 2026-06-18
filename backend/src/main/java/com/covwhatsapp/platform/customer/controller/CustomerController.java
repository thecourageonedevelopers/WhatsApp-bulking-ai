package com.covwhatsapp.platform.customer.controller;

import com.covwhatsapp.platform.common.dto.ApiResponse;
import com.covwhatsapp.platform.common.dto.PageResponse;
import com.covwhatsapp.platform.customer.entity.Customer;
import com.covwhatsapp.platform.customer.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/customers")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('customers:read')")
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<Customer>>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        var pageable = PageRequest.of(page, size,
                Sort.by(Sort.Direction.fromString(direction), sort));
        return ResponseEntity.ok(ApiResponse.ok(customerService.findAll(search, pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Customer>> get(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(customerService.findById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('customers:write')")
    public ResponseEntity<ApiResponse<Customer>> create(@RequestBody Customer customer) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(customerService.create(customer)));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('customers:write')")
    public ResponseEntity<ApiResponse<Customer>> update(@PathVariable UUID id, @RequestBody Customer patch) {
        return ResponseEntity.ok(ApiResponse.ok(customerService.update(id, patch)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('customers:delete')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        customerService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Customer deleted", null));
    }
}
