package com.covwhatsapp.platform.knowledgebase.service;

import com.covwhatsapp.platform.common.dto.PageResponse;
import com.covwhatsapp.platform.common.exception.BusinessException;
import com.covwhatsapp.platform.common.util.SecurityUtils;
import com.covwhatsapp.platform.knowledgebase.entity.KnowledgeDocument;
import com.covwhatsapp.platform.knowledgebase.repository.KnowledgeDocumentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeBaseService {

    private final KnowledgeDocumentRepository documentRepository;
    private final WebClient.Builder webClientBuilder;

    private String apiKey;
    private String baseUrl;

    public PageResponse<KnowledgeDocument> findAll(Pageable pageable) {
        UUID tenantId = SecurityUtils.requireCurrentTenantId();
        return PageResponse.from(documentRepository.findAllByTenantId(tenantId, pageable));
    }

    public KnowledgeDocument findById(UUID id) {
        UUID tenantId = SecurityUtils.requireCurrentTenantId();
        return documentRepository.findById(id)
                .filter(d -> d.getTenantId().equals(tenantId))
                .orElseThrow(() -> BusinessException.notFound("KnowledgeDocument"));
    }

    @Transactional
    public KnowledgeDocument create(KnowledgeDocument document) {
        document.setTenantId(SecurityUtils.requireCurrentTenantId());
        document.setStatus("processing");
        KnowledgeDocument saved = documentRepository.save(document);
        processEmbeddingsAsync(saved.getId());
        return saved;
    }

    @Async
    protected void processEmbeddingsAsync(UUID documentId) {
        try {
            KnowledgeDocument doc = documentRepository.findById(documentId).orElseThrow();
            List<String> chunks = chunkText(doc.getContent(), 500, 50);
            log.info("Processing {} chunks for document {}", chunks.size(), documentId);
            doc.setChunkCount(chunks.size());
            doc.setStatus("ready");
            documentRepository.save(doc);
        } catch (Exception e) {
            log.error("Failed to process document embeddings for {}: {}", documentId, e.getMessage());
            documentRepository.findById(documentId).ifPresent(d -> {
                d.setStatus("error");
                documentRepository.save(d);
            });
        }
    }

    public List<String> searchSimilar(String query, UUID tenantId, int limit) {
        float[] embedding = generateEmbedding(query);
        String embeddingStr = Arrays.toString(embedding).replace("[", "{").replace("]", "}");
        return documentRepository.findSimilarChunks(tenantId, embeddingStr, limit);
    }

    @Transactional
    public void delete(UUID id) {
        KnowledgeDocument doc = findById(id);
        documentRepository.delete(doc);
    }

    private List<String> chunkText(String text, int chunkSize, int overlap) {
        if (text == null || text.isEmpty()) return List.of();
        List<String> chunks = new java.util.ArrayList<>();
        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + chunkSize, text.length());
            chunks.add(text.substring(start, end));
            start += chunkSize - overlap;
            if (start >= text.length()) break;
        }
        return chunks;
    }

    private float[] generateEmbedding(String text) {
        try {
            Map<String, Object> body = Map.of("model", "text-embedding-3-small", "input", text);
            Map<?, ?> response = webClientBuilder.build()
                    .post()
                    .uri(baseUrl + "/embeddings")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (response != null && response.get("data") instanceof List<?> data && !data.isEmpty()) {
                List<?> embeddingList = (List<?>) ((Map<?, ?>) data.get(0)).get("embedding");
                float[] embedding = new float[embeddingList.size()];
                for (int i = 0; i < embeddingList.size(); i++) {
                    embedding[i] = ((Number) embeddingList.get(i)).floatValue();
                }
                return embedding;
            }
        } catch (Exception e) {
            log.error("Failed to generate embedding: {}", e.getMessage());
        }
        return new float[1536];
    }
}
