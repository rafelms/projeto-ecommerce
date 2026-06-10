package com.example.ecommerce_api.config.security;

import com.example.ecommerce_api.exception.BusinessException;
import com.example.ecommerce_api.service.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuthUtils {

    private final JwtService jwtService;

    public Long extractUserIdFromRequest(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new BusinessException("Token não encontrado na requisição.");
        }
        return jwtService.extractUserId(authHeader.substring(7));
    }
}
