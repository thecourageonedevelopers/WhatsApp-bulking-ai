package com.covwhatsapp.platform.conversation.entity;

import com.covwhatsapp.platform.common.entity.TenantAwareEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "conversations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Conversation extends TenantAwareEntity {

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Column(name = "whatsapp_account_id")
    private UUID whatsappAccountId;

    @Column(name = "assigned_to")
    private UUID assignedTo;

    @Column(name = "ai_agent_id")
    private UUID aiAgentId;

    @Column(nullable = false)
    @Builder.Default
    private String status = "open";

    @Column(nullable = false)
    @Builder.Default
    private String channel = "whatsapp";

    private String subject;
    private String summary;

    @Column(name = "ai_mode", nullable = false)
    @Builder.Default
    private boolean aiMode = true;

    @Column(name = "last_message_at")
    private Instant lastMessageAt;

    @Column(name = "resolved_at")
    private Instant resolvedAt;
}
