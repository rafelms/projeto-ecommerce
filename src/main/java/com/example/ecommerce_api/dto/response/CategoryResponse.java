package com.example.ecommerce_api.dto.response;

import com.example.ecommerce_api.domain.entity.Category;

import java.util.List;

public record CategoryResponse(
        Long id,
        String name,
        String slug,
        List<CategoryResponse> children
) {
    public static CategoryResponse from(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getSlug(),
                category.getChildren().stream()
                        .map(CategoryResponse::from)
                        .toList()
        );
    }
}