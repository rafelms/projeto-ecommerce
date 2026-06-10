package com.example.ecommerce_api.dto.response;

import com.example.ecommerce_api.domain.entity.SavedPaymentMethod;

public record SavedPaymentMethodResponse(
        Long id,
        String cardBrand,
        String cardLastFour,
        boolean isDefault
) {
    public static SavedPaymentMethodResponse from(SavedPaymentMethod s) {
        return new SavedPaymentMethodResponse(
                s.getId(),
                s.getCardBrand(),
                s.getCardLastFour(),
                s.isDefault()
        );
    }
}