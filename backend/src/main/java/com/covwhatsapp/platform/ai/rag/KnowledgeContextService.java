package com.covwhatsapp.platform.ai.rag;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeContextService {

    private static final Duration CACHE_TTL = Duration.ofMinutes(30);
    private static final String KEY_PREFIX = "rag:";

    private final RetrievalService retrievalService;
    private final RedisTemplate<String, String> redisTemplate;

    public String getContext(String query, UUID tenantId) {
        String cacheKey = KEY_PREFIX + tenantId + ":" + Math.abs(query.hashCode());
        try {
            String cached = redisTemplate.opsForValue().get(cacheKey);
            if (cached != null) return cached;
        } catch (Exception e) {
            log.warn("Redis read failed for RAG cache key {}", cacheKey);
        }

        String context = retrievalService.retrieve(query, tenantId);

        if (!context.isBlank()) {
            try {
                redisTemplate.opsForValue().set(cacheKey, context, CACHE_TTL);
            } catch (Exception e) {
                log.warn("Redis write failed for RAG cache key {}", cacheKey);
            }
        }

        return context;
    }
}
