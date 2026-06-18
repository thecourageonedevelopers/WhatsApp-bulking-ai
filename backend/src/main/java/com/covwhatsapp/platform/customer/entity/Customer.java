package com.covwhatsapp.platform.customer.entity;

import com.covwhatsapp.platform.common.entity.TenantAwareEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;
import java.util.Map;

@Entity
@Table(name = "customers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Customer extends TenantAwareEntity {

    @Column(name = "whatsapp_id")
    private String whatsappId;

    @Column(name = "phone_number")
    private String phoneNumber;

    private String name;
    private String email;

    @Column(name = "avatar_url")
    private String avatarUrl;

    private String locale;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(columnDefinition = "text[]")
    private List<String> tags;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "custom_fields", columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> customFields = Map.of();

    private String notes;

    @Column(nullable = false)
    @Builder.Default
    private String status = "active";
}
