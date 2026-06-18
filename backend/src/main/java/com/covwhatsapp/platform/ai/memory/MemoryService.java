package com.covwhatsapp.platform.ai.memory;

import com.covwhatsapp.platform.ai.service.ConversationMemoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MemoryService {

    private final ConversationMemoryService conversationMemoryService;

    public List<Map<String, String>> getHistory(UUID conversationId) {
        return conversationMemoryService.getShortTermMemory(conversationId);
    }

    public String getSummary(UUID conversationId) {
        List<Map<String, String>> history = conversationMemoryService.getShortTermMemory(conversationId);
        if (history.isEmpty()) return "";
        return history.stream()
                .map(m -> m.get("role") + ": " + m.get("content"))
                .collect(Collectors.joining("\n"));
    }

    public void append(UUID conversationId, String role, String content) {
        conversationMemoryService.appendToMemory(conversationId, role, content);
    }

    public void clear(UUID conversationId) {
        conversationMemoryService.clearMemory(conversationId);
    }
}
