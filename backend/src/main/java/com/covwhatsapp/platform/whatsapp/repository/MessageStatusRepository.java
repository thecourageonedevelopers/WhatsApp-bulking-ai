package com.covwhatsapp.platform.whatsapp.repository;

import com.covwhatsapp.platform.whatsapp.entity.MessageStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MessageStatusRepository extends JpaRepository<MessageStatus, UUID> {
    List<MessageStatus> findAllByWhatsappMessageId(String whatsappMessageId);
}
