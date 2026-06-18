package com.covwhatsapp.platform.ai.service;

import com.covwhatsapp.platform.conversation.entity.Message;
import com.covwhatsapp.platform.conversation.repository.MessageRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConversationMemoryService {

    private final RedisTemplate<String, String> redisTemplate;
    private final MessageRepository messageRepository;
    private final ObjectMapper objectMapper;

    private static final int SHORT_TERM_WINDOW = 20;
    private static final int SHORT_TERM_TTL_HOURS = 2;

    /**
     * Get recent messages as AI context (short-term memory from Redis, fallback to DB).
     */
    public List<Map<String, String>> getShortTermMemory(UUID conversationId) {
        String key = "memory:conv:" + conversationId;
        try {
            String cached = redisTemplate.opsForValue().get(key);
            if (cached != null) {
                return objectMapper.readValue(cached, new TypeReference<>() {});
            }
        } catch (Exception e) {
            log.warn("Redis read failed for conversation memory", e);
        }

        List<Message> messages = messageRepository.findRecentByConversationId(
                conversationId, PageRequest.of(0, SHORT_TERM_WINDOW)
        );

        List<Map<String, String>> context = new ArrayList<>();
        for (Message msg : messages) {
            String role = switch (msg.getSenderType()) {
                case "customer" -> "user";
                case "ai" -> "assistant";
                default -> "user";
            };
            context.add(Map.of("role", role, "content", msg.getContent() != null ? msg.getContent() : ""));
        }

        try {
            redisTemplate.opsForValue().set(key, objectMapper.writeValueAsString(context),
                    SHORT_TERM_TTL_HOURS, TimeUnit.HOURS);
        } catch (Exception e) {
            log.warn("Redis write failed for conversation memory", e);
        }

        return context;
    }

    /**
     * Append a new message to the in-memory context and refresh TTL.
     */
    public void appendToMemory(UUID conversationId, String role, String content) {
        String key = "memory:conv:" + conversationId;
        try {
            List<Map<String, String>> context = getShortTermMemory(conversationId);
            context.add(Map.of("role", role, "content", content));
            if (context.size() > SHORT_TERM_WINDOW) {
                context = context.subList(context.size() - SHORT_TERM_WINDOW, context.size());
            }
            redisTemplate.opsForValue().set(key, objectMapper.writeValueAsString(context),
                    SHORT_TERM_TTL_HOURS, TimeUnit.HOURS);
        } catch (Exception e) {
            log.warn("Failed to append to conversation memory", e);
        }
    }

    public void clearMemory(UUID conversationId) {
        redisTemplate.delete("memory:conv:" + conversationId);
    }

    /**
     * Store customer profile data (long-term memory).
     */
    public void storeCustomerProfile(UUID customerId, Map<String, Object> profile) {
        String key = "profile:customer:" + customerId;
        try {
            redisTemplate.opsForValue().set(key, objectMapper.writeValueAsString(profile), 7, TimeUnit.DAYS);
        } catch (Exception e) {
            log.warn("Failed to store customer profile", e);
        }
    }

    public Map<String, Object> getCustomerProfile(UUID customerId) {
        String key = "profile:customer:" + customerId;
        try {
            String cached = redisTemplate.opsForValue().get(key);
            if (cached != null) {
                return objectMapper.readValue(cached, new TypeReference<>() {});
            }
        } catch (Exception e) {
            log.warn("Failed to retrieve customer profile", e);
        }
        return Map.of();
    }
}
