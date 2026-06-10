package com.example.ecommerce_api.dto.response;

import com.example.ecommerce_api.domain.entity.Product;

import java.math.BigDecimal;
import java.util.List;

public record ProductDetailResponse(
        Long id,
        String name,
        String slug,
        String description,
        BigDecimal price,
        BigDecimal promotionalPrice,
        String sku,
        Integer availableStock,
        boolean isActive,
        CategoryResponse category,
        List<ProductImageResponse> images
) {
    public static ProductDetailResponse from(Product p) {
        return new ProductDetailResponse(
                p.getId(),
                p.getName(),
                p.getSlug(),
                p.getDescription(),
                p.getPrice(),
                p.getPromotionalPrice(),
                p.getSku(),
                p.getAvailableStock(),
                p.isActive(),
                CategoryResponse.from(p.getCategory()),
                p.getImages().stream()
                        .map(ProductImageResponse::from)
                        .toList()
        );
    }
}
