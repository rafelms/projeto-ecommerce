package com.example.ecommerce_api.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CouponRequest(

        @NotBlank(message = "Código é obrigatório.")
        @Size(max = 50, message = "Código deve ter no máximo 50 caracteres.")
        String code,

        // PERCENTAGE | FIXED_AMOUNT | FREE_SHIPPING
        @NotBlank(message = "Tipo é obrigatório.")
        String type,

        @NotNull(message = "Valor é obrigatório.")
        @DecimalMin(value = "0.01", message = "Valor deve ser maior que zero.")
        BigDecimal value,

        // Pedido mínimo para uso — null = sem restrição
        @DecimalMin(value = "0.01")
        BigDecimal minOrderAmount,

        // Limite global de usos — null = ilimitado
        @Min(value = 1)
        Integer maxUses,

        // Limite por usuário — padrão 1
        @Min(value = 1)
        Integer maxUsesPerUser,

        boolean isActive,

        @NotNull(message = "Data de início é obrigatória.")
        LocalDateTime validFrom,

        // Null = sem expiração
        LocalDateTime validUntil
) {}