package com.covwhatsapp.platform.ticket.repository;

import com.covwhatsapp.platform.ticket.entity.TicketComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TicketCommentRepository extends JpaRepository<TicketComment, UUID> {
    List<TicketComment> findAllByTicketIdOrderByCreatedAtAsc(UUID ticketId);
}
