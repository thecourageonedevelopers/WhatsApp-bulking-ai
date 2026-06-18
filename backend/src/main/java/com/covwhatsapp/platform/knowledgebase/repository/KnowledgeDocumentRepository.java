package com.covwhatsapp.platform.knowledgebase.repository;

import com.covwhatsapp.platform.knowledgebase.entity.KnowledgeDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

@Repository
public interface KnowledgeDocumentRepository extends JpaRepository<KnowledgeDocument, UUID> {
    Page<KnowledgeDocument> findAllByTenantId(UUID tenantId, Pageable pageable);
    Page<KnowledgeDocument> findAllByTenantIdAndStatus(UUID tenantId, String status, Pageable pageable);

    @Query("""
            SELECT d FROM KnowledgeDocument d
            WHERE d.tenantId = :tenantId AND d.status = 'ready'
            AND (LOWER(d.title) LIKE LOWER(CONCAT('%', :query, '%'))
              OR LOWER(d.content) LIKE LOWER(CONCAT('%', :query, '%')))
            ORDER BY d.createdAt DESC
            """)
    List<KnowledgeDocument> searchByText(@Param("tenantId") UUID tenantId,
                                          @Param("query") String query,
                                          Pageable pageable);

    @Query(value = """
            SELECT kc.content FROM knowledge_chunks kc
            WHERE kc.tenant_id = :tenantId
            ORDER BY kc.embedding <=> CAST(:queryEmbedding AS vector)
            LIMIT :limit
            """, nativeQuery = true)
    List<String> findSimilarChunks(UUID tenantId, String queryEmbedding, int limit);
}
