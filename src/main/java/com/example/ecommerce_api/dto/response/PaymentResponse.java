package com.example.ecommerce_api.dto.response;

import com.example.ecommerce_api.domain.entity.Payment;
import com.example.ecommerce_api.domain.enums.PaymentMethod;
import com.example.ecommerce_api.domain.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long id,
        PaymentMethod method,
        PaymentStatus status,
        BigDecimal amount,
        String pixKey,
        String boletoUrl,
        String boletoBarcode,
        String cardLastFour,
        String cardBrand,
        Integer installments,
        LocalDateTime expiresAt,
        LocalDateTime paidAt
) {
    public static PaymentResponse from(Payment p) {
        return new PaymentResponse(
                p.getId(),
                p.getMethod(),
                p.getStatus(),
                p.getAmount(),
                p.getPixKey(),
                p.getBoletoUrl(),
                p.getBoletoBarcode(),
                p.getCardLastFour(),
                p.getCardBrand(),
                p.getInstallments(),
                p.getExpiresAt(),
                p.getPaidAt()
        );
    }
}
