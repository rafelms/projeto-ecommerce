package com.example.ecommerce_api.dto.response;

import com.example.ecommerce_api.domain.entity.CartItem;
import com.example.ecommerce_api.domain.entity.Product;
import com.example.ecommerce_api.domain.entity.ProductImage;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
public record CartItemResponse(
        Long productId,
        String productName,
        String productImageUrl,
        BigDecimal unitPrice,
        Integer quantity,
        BigDecimal subtotal,
        LocalDateTime expiresAt
) {
    public static CartItemResponse from(CartItem item) {
        Product p = item.getProduct();
        String imageUrl = p.getImages().stream()
                .filter(ProductImage::isPrimary)
                .map(ProductImage::getUrl)
                .findFirst()
                .orElse(null);

        return CartItemResponse.builder()
                .productId(p.getId())
                .productName(p.getName())
                .productImageUrl(imageUrl)
                .unitPrice(p.getPromotionalPrice() != null ? p.getPromotionalPrice() : p.getPrice())
                .quantity(item.getQuantity())
                .subtotal((p.getPromotionalPrice() != null ? p.getPromotionalPrice() : p.getPrice())
                        .multiply(BigDecimal.valueOf(item.getQuantity())))
                .expiresAt(item.getExpiresAt())
                .build();
    }
}