package com.covwhatsapp.platform.knowledgebase.controller;

import com.covwhatsapp.platform.common.dto.ApiResponse;
import com.covwhatsapp.platform.common.dto.PageResponse;
import com.covwhatsapp.platform.knowledgebase.entity.KnowledgeDocument;
import com.covwhatsapp.platform.knowledgebase.service.KnowledgeBaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/knowledge")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('knowledge:read')")
public class KnowledgeBaseController {

    private final KnowledgeBaseService knowledgeBaseService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<KnowledgeDocument>>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(ApiResponse.ok(knowledgeBaseService.findAll(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<KnowledgeDocument>> get(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(knowledgeBaseService.findById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('knowledge:write')")
    public ResponseEntity<ApiResponse<KnowledgeDocument>> create(@RequestBody KnowledgeDocument document) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(knowledgeBaseService.create(document)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('knowledge:write')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        knowledgeBaseService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Document deleted", null));
    }
}
