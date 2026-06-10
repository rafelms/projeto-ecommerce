package com.example.ecommerce_api.dto.response;

import com.example.ecommerce_api.domain.entity.Coupon;
import com.example.ecommerce_api.domain.enums.CouponType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AdminCouponResponse(
        Long id,
        String code,
        CouponType type,
        BigDecimal value,
        BigDecimal minOrderAmount,
        Integer maxUses,
        Integer usesCount,
        Integer maxUsesPerUser,
        boolean isActive,
        LocalDateTime validFrom,
        LocalDateTime validUntil
) {
    public static AdminCouponResponse from(Coupon c) {
        return new AdminCouponResponse(
                c.getId(),
                c.getCode(),
                c.getType(),
                c.getValue(),
                c.getMinOrderAmount(),
                c.getMaxUses(),
                c.getUsesCount(),
                c.getMaxUsesPerUser(),
                c.isActive(),
                c.getValidFrom(),
                c.getValidUntil()
        );
    }
}