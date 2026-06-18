package com.covwhatsapp.platform.ticket.service;

import com.covwhatsapp.platform.common.dto.PageResponse;
import com.covwhatsapp.platform.common.exception.BusinessException;
import com.covwhatsapp.platform.common.util.SecurityUtils;
import com.covwhatsapp.platform.ticket.entity.Ticket;
import com.covwhatsapp.platform.ticket.entity.TicketComment;
import com.covwhatsapp.platform.ticket.repository.TicketCommentRepository;
import com.covwhatsapp.platform.ticket.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final TicketCommentRepository commentRepository;

    public PageResponse<Ticket> findAll(String status, String priority, Pageable pageable) {
        UUID tenantId = SecurityUtils.requireCurrentTenantId();
        return PageResponse.from(ticketRepository.findFiltered(tenantId, status, priority, pageable));
    }

    public Ticket findById(UUID id) {
        UUID tenantId = SecurityUtils.requireCurrentTenantId();
        return ticketRepository.findById(id)
                .filter(t -> t.getTenantId().equals(tenantId))
                .orElseThrow(() -> BusinessException.notFound("Ticket"));
    }

    @Transactional
    public Ticket create(Ticket ticket) {
        ticket.setTenantId(SecurityUtils.requireCurrentTenantId());
        return ticketRepository.save(ticket);
    }

    @Transactional
    public Ticket update(UUID id, Ticket patch) {
        Ticket existing = findById(id);
        if (patch.getTitle() != null) existing.setTitle(patch.getTitle());
        if (patch.getDescription() != null) existing.setDescription(patch.getDescription());
        if (patch.getPriority() != null) existing.setPriority(patch.getPriority());
        if (patch.getStatus() != null) {
            existing.setStatus(patch.getStatus());
            if ("resolved".equals(patch.getStatus())) {
                existing.setResolvedAt(Instant.now());
            }
        }
        if (patch.getAssignedTo() != null) existing.setAssignedTo(patch.getAssignedTo());
        if (patch.getTags() != null) existing.setTags(patch.getTags());
        if (patch.getDueAt() != null) existing.setDueAt(patch.getDueAt());
        return ticketRepository.save(existing);
    }

    @Transactional
    public TicketComment addComment(UUID ticketId, String content, boolean isInternal) {
        findById(ticketId);
        UUID userId = SecurityUtils.requireCurrentUserId();
        UUID tenantId = SecurityUtils.requireCurrentTenantId();
        TicketComment comment = TicketComment.builder()
                .ticketId(ticketId)
                .tenantId(tenantId)
                .authorId(userId)
                .content(content)
                .isInternal(isInternal)
                .build();
        return commentRepository.save(comment);
    }

    public List<TicketComment> getComments(UUID ticketId) {
        findById(ticketId);
        return commentRepository.findAllByTicketIdOrderByCreatedAtAsc(ticketId);
    }

    @Transactional
    public void delete(UUID id) {
        Ticket ticket = findById(id);
        ticketRepository.delete(ticket);
    }
}
