package com.covwhatsapp.platform.conversation.service;

import com.covwhatsapp.platform.common.dto.PageResponse;
import com.covwhatsapp.platform.common.exception.BusinessException;
import com.covwhatsapp.platform.common.util.SecurityUtils;
import com.covwhatsapp.platform.conversation.entity.Conversation;
import com.covwhatsapp.platform.conversation.entity.Message;
import com.covwhatsapp.platform.conversation.repository.ConversationRepository;
import com.covwhatsapp.platform.conversation.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;

    public PageResponse<Conversation> findAll(String status, UUID assignedTo, Pageable pageable) {
        UUID tenantId = SecurityUtils.requireCurrentTenantId();
        return PageResponse.from(conversationRepository.findFiltered(tenantId, status, assignedTo, pageable));
    }

    public Conversation findById(UUID id) {
        UUID tenantId = SecurityUtils.requireCurrentTenantId();
        return conversationRepository.findById(id)
                .filter(c -> c.getTenantId().equals(tenantId))
                .orElseThrow(() -> BusinessException.notFound("Conversation"));
    }

    @Transactional
    public Conversation findOrCreate(UUID customerId, UUID whatsappAccountId, UUID tenantId) {
        return conversationRepository.findByCustomerIdAndStatusAndTenantId(customerId, "open", tenantId)
                .orElseGet(() -> conversationRepository.save(Conversation.builder()
                        .tenantId(tenantId)
                        .customerId(customerId)
                        .whatsappAccountId(whatsappAccountId)
                        .status("open")
                        .channel("whatsapp")
                        .aiMode(true)
                        .lastMessageAt(Instant.now())
                        .build()));
    }

    @Transactional
    public Message addMessage(UUID conversationId, Message message, UUID tenantId) {
        Conversation conv = conversationRepository.findById(conversationId)
                .filter(c -> c.getTenantId().equals(tenantId))
                .orElseThrow(() -> BusinessException.notFound("Conversation"));

        message.setConversationId(conversationId);
        message.setTenantId(tenantId);
        Message saved = messageRepository.save(message);

        conv.setLastMessageAt(Instant.now());
        conversationRepository.save(conv);

        return saved;
    }

    public PageResponse<Message> getMessages(UUID conversationId, Pageable pageable) {
        findById(conversationId);
        return PageResponse.from(messageRepository.findAllByConversationIdOrderByCreatedAtDesc(conversationId, pageable));
    }

    @Transactional
    public Conversation assign(UUID id, UUID agentId) {
        Conversation conv = findById(id);
        conv.setAssignedTo(agentId);
        conv.setAiMode(false);
        return conversationRepository.save(conv);
    }

    @Transactional
    public Conversation resolve(UUID id) {
        Conversation conv = findById(id);
        conv.setStatus("resolved");
        conv.setResolvedAt(Instant.now());
        return conversationRepository.save(conv);
    }

    @Transactional
    public Conversation toggleAiMode(UUID id, boolean aiMode) {
        Conversation conv = findById(id);
        conv.setAiMode(aiMode);
        return conversationRepository.save(conv);
    }

    @Transactional
    public Conversation toggleAiMode(UUID id, UUID tenantId, boolean aiMode) {
        Conversation conv = conversationRepository.findById(id)
                .filter(c -> c.getTenantId().equals(tenantId))
                .orElseThrow(() -> BusinessException.notFound("Conversation"));
        conv.setAiMode(aiMode);
        return conversationRepository.save(conv);
    }
}
