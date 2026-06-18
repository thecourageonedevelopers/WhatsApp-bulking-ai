package com.covwhatsapp.platform.conversation.controller;

import com.covwhatsapp.platform.common.dto.ApiResponse;
import com.covwhatsapp.platform.common.dto.PageResponse;
import com.covwhatsapp.platform.conversation.entity.Conversation;
import com.covwhatsapp.platform.conversation.entity.Message;
import com.covwhatsapp.platform.conversation.service.ConversationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/conversations")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('conversations:read')")
public class ConversationController {

    private final ConversationService conversationService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<Conversation>>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) UUID assignedTo
    ) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "lastMessageAt"));
        return ResponseEntity.ok(ApiResponse.ok(conversationService.findAll(status, assignedTo, pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Conversation>> get(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(conversationService.findById(id)));
    }

    @GetMapping("/{id}/messages")
    public ResponseEntity<ApiResponse<PageResponse<Message>>> getMessages(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size
    ) {
        var pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(ApiResponse.ok(conversationService.getMessages(id, pageable)));
    }

    @PostMapping("/{id}/assign")
    @PreAuthorize("hasAuthority('conversations:write')")
    public ResponseEntity<ApiResponse<Conversation>> assign(@PathVariable UUID id, @RequestParam UUID agentId) {
        return ResponseEntity.ok(ApiResponse.ok(conversationService.assign(id, agentId)));
    }

    @PostMapping("/{id}/resolve")
    @PreAuthorize("hasAuthority('conversations:write')")
    public ResponseEntity<ApiResponse<Conversation>> resolve(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(conversationService.resolve(id)));
    }

    @PatchMapping("/{id}/ai-mode")
    @PreAuthorize("hasAuthority('conversations:write')")
    public ResponseEntity<ApiResponse<Conversation>> toggleAiMode(
            @PathVariable UUID id, @RequestParam boolean enabled
    ) {
        return ResponseEntity.ok(ApiResponse.ok(conversationService.toggleAiMode(id, enabled)));
    }
}
