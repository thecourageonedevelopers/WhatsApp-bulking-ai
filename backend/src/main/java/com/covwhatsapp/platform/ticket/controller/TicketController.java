package com.covwhatsapp.platform.ticket.controller;

import com.covwhatsapp.platform.common.dto.ApiResponse;
import com.covwhatsapp.platform.common.dto.PageResponse;
import com.covwhatsapp.platform.ticket.entity.Ticket;
import com.covwhatsapp.platform.ticket.entity.TicketComment;
import com.covwhatsapp.platform.ticket.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/tickets")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('tickets:read')")
public class TicketController {

    private final TicketService ticketService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<Ticket>>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority
    ) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(ApiResponse.ok(ticketService.findAll(status, priority, pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Ticket>> get(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(ticketService.findById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('tickets:write')")
    public ResponseEntity<ApiResponse<Ticket>> create(@RequestBody Ticket ticket) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(ticketService.create(ticket)));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('tickets:write')")
    public ResponseEntity<ApiResponse<Ticket>> update(@PathVariable UUID id, @RequestBody Ticket patch) {
        return ResponseEntity.ok(ApiResponse.ok(ticketService.update(id, patch)));
    }

    @GetMapping("/{id}/comments")
    public ResponseEntity<ApiResponse<List<TicketComment>>> getComments(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(ticketService.getComments(id)));
    }

    @PostMapping("/{id}/comments")
    @PreAuthorize("hasAuthority('tickets:write')")
    public ResponseEntity<ApiResponse<TicketComment>> addComment(
            @PathVariable UUID id,
            @RequestBody Map<String, Object> body
    ) {
        String content = String.valueOf(body.get("content"));
        boolean isInternal = Boolean.TRUE.equals(body.get("internal"));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(ticketService.addComment(id, content, isInternal)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('tickets:delete')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        ticketService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Ticket deleted", null));
    }
}
