package com.example.ecommerce_api.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public record AdminProductRequest(

        @NotBlank(message = "Nome é obrigatório.")
        @Size(max = 255)
        String name,

        @NotNull(message = "Categoria é obrigatória.")
        Long categoryId,

        String description,

        @NotNull(message = "Preço é obrigatório.")
        @DecimalMin(value = "0.01", message = "Preço deve ser maior que zero.")
        BigDecimal price,

        // Opcional — null remove o preço promocional
        @DecimalMin(value = "0.01")
        BigDecimal promotionalPrice,

        @Size(max = 100)
        String sku,

        @NotNull(message = "Estoque é obrigatório.")
        @Min(value = 0, message = "Estoque não pode ser negativo.")
        Integer stockQuantity,

        boolean isActive,

        // URLs das imagens — primeira da lista será a primária
        List<String> imageUrls
) {}