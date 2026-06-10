package com.example.ecommerce_api.dto.response;

import com.example.ecommerce_api.domain.entity.User;

import java.time.LocalDateTime;

public record UserProfileResponse(
        Long id,
        String name,
        String email,
        String phone,
        String role,
        boolean mfaEnabled,
        LocalDateTime privacyAcceptedAt,
        LocalDateTime createdAt
) {
    public static UserProfileResponse from(User user) {
        return new UserProfileResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole().name(),
                user.isMfaEnabled(),
                user.getPrivacyAcceptedAt(),
                user.getCreatedAt()
        );
    }
}