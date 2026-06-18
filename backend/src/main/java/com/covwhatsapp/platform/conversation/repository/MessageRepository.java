package com.covwhatsapp.platform.conversation.repository;

import com.covwhatsapp.platform.conversation.entity.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MessageRepository extends JpaRepository<Message, UUID> {
    Page<Message> findAllByConversationIdOrderByCreatedAtDesc(UUID conversationId, Pageable pageable);
    Optional<Message> findByWhatsappMessageId(String whatsappMessageId);

    @Query("""
            SELECT m FROM Message m
            WHERE m.conversationId = :conversationId
            ORDER BY m.createdAt ASC
            """)
    List<Message> findRecentByConversationId(UUID conversationId, Pageable pageable);

    long countByConversationId(UUID conversationId);
}
