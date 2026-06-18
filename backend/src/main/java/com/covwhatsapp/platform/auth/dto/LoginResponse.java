package com.covwhatsapp.platform.auth.dto;

import java.util.UUID;

public record LoginResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        UUID userId,
        UUID tenantId,
        String email,
        String fullName,
        String role
) {
    public static LoginResponse of(String accessToken, String refreshToken, long expiresIn,
                                    UUID userId, UUID tenantId, String email, String fullName, String role) {
        return new LoginResponse(accessToken, refreshToken, "Bearer", expiresIn, userId, tenantId, email, fullName, role);
    }
}
