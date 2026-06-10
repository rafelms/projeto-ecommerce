package com.example.ecommerce_api.dto.response;

import lombok.Builder;

@Builder
public record AuthResponse(
        String accessToken,
        String refreshToken,
        Long userId,
        String name,
        String email,
        String role
) {}