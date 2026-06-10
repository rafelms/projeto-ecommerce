package com.example.ecommerce_api.dto.response;

import com.example.ecommerce_api.domain.entity.Product;

import java.math.BigDecimal;

public record ProductSummaryResponse(
        Long id,
        String name,
        String slug,
        BigDecimal price,
        BigDecimal promotionalPrice,
        String primaryImageUrl,
        Integer availableStock,
        String categoryName
) {
    public static ProductSummaryResponse from(Product p) {
        String imageUrl = p.getImages().stream()
                .filter(img -> img.isPrimary())
                .map(img -> img.getUrl())
                .findFirst()
                .orElse(null);

        return new ProductSummaryResponse(
                p.getId(),
                p.getName(),
                p.getSlug(),
                p.getPrice(),
                p.getPromotionalPrice(),
                imageUrl,
                p.getAvailableStock(),
                p.getCategory().getName()
        );
    }
}
