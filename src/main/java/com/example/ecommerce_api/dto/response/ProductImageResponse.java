package com.example.ecommerce_api.dto.response;


import com.example.ecommerce_api.domain.entity.ProductImage;

public record ProductImageResponse(
        Long id,
        String url,
        boolean isPrimary,
        Integer displayOrder
) {
    public static ProductImageResponse from(ProductImage img) {
        return new ProductImageResponse(
                img.getId(),
                img.getUrl(),
                img.isPrimary(),
                img.getDisplayOrder()
        );
    }
}
