package com.covwhatsapp.platform.whatsapp.entity;

import com.covwhatsapp.platform.common.entity.TenantAwareEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.Instant;

@Entity
@Table(name = "whatsapp_accounts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class WhatsAppAccount extends TenantAwareEntity {

    @Column(name = "phone_number_id", nullable = false, unique = true)
    private String phoneNumberId;

    @Column(name = "waba_id", nullable = false)
    private String wabaId;

    @Column(name = "phone_number", nullable = false)
    private String phoneNumber;

    @Column(name = "display_name")
    private String displayName;

    @Column(name = "access_token", nullable = false, columnDefinition = "TEXT")
    private String accessToken;

    @Column(name = "webhook_secret")
    private String webhookSecret;

    @Column(nullable = false)
    @Builder.Default
    private String status = "active";

    @Column(name = "verified_at")
    private Instant verifiedAt;
}
