package com.example.ecommerce_api.dto.response;

import com.example.ecommerce_api.domain.enums.CouponType;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record CouponValidationResponse(
        String code,
        CouponType type,
        BigDecimal discountAmount,
        boolean freeShipping
) {}