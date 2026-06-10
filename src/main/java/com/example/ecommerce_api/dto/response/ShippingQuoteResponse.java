package com.example.ecommerce_api.dto.response;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record ShippingQuoteResponse(
        String cep,
        String city,
        String state,
        BigDecimal cost,
        boolean freeShipping,
        int estimatedDays
) {}
