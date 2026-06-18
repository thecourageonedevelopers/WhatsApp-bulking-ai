package com.covwhatsapp.platform.ai.rag;

import com.covwhatsapp.platform.knowledgebase.repository.KnowledgeDocumentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RetrievalService {

    private static final int MAX_CHUNKS = 3;
    private static final int SNIPPET_LENGTH = 600;

    private final KnowledgeDocumentRepository documentRepository;

    public String retrieve(String query, UUID tenantId) {
        if (query == null || query.isBlank() || tenantId == null) return "";
        try {
            var docs = documentRepository.searchByText(tenantId, query, PageRequest.of(0, MAX_CHUNKS));
            if (docs.isEmpty()) return "";
            return docs.stream()
                    .map(doc -> {
                        String snippet = doc.getContent().length() > SNIPPET_LENGTH
                                ? doc.getContent().substring(0, SNIPPET_LENGTH) + "..."
                                : doc.getContent();
                        return "## " + doc.getTitle() + "\n" + snippet;
                    })
                    .collect(Collectors.joining("\n\n"));
        } catch (Exception e) {
            log.warn("Knowledge retrieval failed for query '{}': {}", query, e.getMessage());
            return "";
        }
    }
}
