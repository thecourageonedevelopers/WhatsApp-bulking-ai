package com.covwhatsapp.platform.whatsapp.entity;

import com.covwhatsapp.platform.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.Instant;

@Entity
@Table(name = "message_status")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class MessageStatus extends BaseEntity {

    @Column(name = "whatsapp_message_id", nullable = false)
    private String whatsappMessageId;

    @Column(nullable = false)
    private String status;

    @Column(name = "recipient_id")
    private String recipientId;

    @Column(name = "received_at", nullable = false)
    private Instant receivedAt;
}
