package com.covwhatsapp.platform.ai.controller;

import com.covwhatsapp.platform.ai.entity.AiAgent;
import com.covwhatsapp.platform.ai.repository.AiAgentRepository;
import com.covwhatsapp.platform.common.dto.ApiResponse;
import com.covwhatsapp.platform.common.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/ai/agents")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ai_agents:read')")
public class AiAgentController {

    private final AiAgentRepository agentRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<AiAgent>>> list() {
        UUID tenantId = SecurityUtils.requireCurrentTenantId();
        return ResponseEntity.ok(ApiResponse.ok(agentRepository.findAllByTenantId(tenantId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AiAgent>> get(@PathVariable UUID id) {
        UUID tenantId = SecurityUtils.requireCurrentTenantId();
        return agentRepository.findById(id)
                .filter(a -> a.getTenantId().equals(tenantId))
                .map(a -> ResponseEntity.ok(ApiResponse.ok(a)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ai_agents:write')")
    public ResponseEntity<ApiResponse<AiAgent>> create(@RequestBody AiAgent agent) {
        agent.setTenantId(SecurityUtils.requireCurrentTenantId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(agentRepository.save(agent)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ai_agents:write')")
    public ResponseEntity<ApiResponse<AiAgent>> update(@PathVariable UUID id, @RequestBody AiAgent patch) {
        UUID tenantId = SecurityUtils.requireCurrentTenantId();
        return agentRepository.findById(id)
                .filter(a -> a.getTenantId().equals(tenantId))
                .map(existing -> {
                    if (patch.getName() != null) existing.setName(patch.getName());
                    if (patch.getSystemPrompt() != null) existing.setSystemPrompt(patch.getSystemPrompt());
                    if (patch.getModel() != null) existing.setModel(patch.getModel());
                    if (patch.getTemperature() != null) existing.setTemperature(patch.getTemperature());
                    if (patch.getMaxTokens() != null) existing.setMaxTokens(patch.getMaxTokens());
                    if (patch.getConfig() != null) existing.setConfig(patch.getConfig());
                    existing.setActive(patch.isActive());
                    return ResponseEntity.ok(ApiResponse.ok(agentRepository.save(existing)));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ai_agents:write')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        UUID tenantId = SecurityUtils.requireCurrentTenantId();
        agentRepository.findById(id)
                .filter(a -> a.getTenantId().equals(tenantId))
                .ifPresent(agentRepository::delete);
        return ResponseEntity.ok(ApiResponse.ok("Agent deleted", null));
    }
}
