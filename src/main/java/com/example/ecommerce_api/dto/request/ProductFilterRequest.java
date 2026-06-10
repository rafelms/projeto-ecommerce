package com.example.ecommerce_api.dto.request;

import java.math.BigDecimal;

public record ProductFilterRequest(
        String search,
        Long categoryId,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        Boolean onSale,       // apenas produtos com preço promocional
        String sortBy,        // price_asc, price_desc, newest
        Integer page,
        Integer size
) {
    // Valores padrão
    public int getPage() { return page != null ? page : 0; }
    public int getSize() { return size != null && size <= 50 ? size : 20; }
    public String getSortBy() { return sortBy != null ? sortBy : "newest"; }
}
