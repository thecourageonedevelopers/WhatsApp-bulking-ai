package com.covwhatsapp.platform.ai.tool;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ToolRegistry {

    private final Map<String, Tool> tools;

    public ToolRegistry(List<Tool> toolList) {
        this.tools = toolList.stream()
                .collect(Collectors.toMap(Tool::name, t -> t));
        log.info("ToolRegistry loaded {} tools: {}", tools.size(), tools.keySet());
    }

    public Optional<Tool> get(String name) {
        return Optional.ofNullable(tools.get(name));
    }

    public Map<String, Tool> all() {
        return Map.copyOf(tools);
    }
}
