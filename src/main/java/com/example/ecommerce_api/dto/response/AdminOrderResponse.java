package com.example.ecommerce_api.dto.response;

import com.example.ecommerce_api.domain.entity.Order;
import com.example.ecommerce_api.domain.enums.OrderStatus;
import com.example.ecommerce_api.domain.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record AdminOrderResponse(
        Long id,
        Long userId,
        String customerName,
        String customerEmail,
        OrderStatus status,
        PaymentStatus paymentStatus,
        BigDecimal total,
        String trackingCode,
        LocalDateTime createdAt,
        List<OrderItemResponse> items,
        PaymentResponse payment
) {
    public static AdminOrderResponse from(Order order) {
        return new AdminOrderResponse(
                order.getId(),
                order.getUser().getId(),
                order.getUser().getName(),
                order.getUser().getEmail(),
                order.getStatus(),
                order.getPaymentStatus(),
                order.getTotal(),
                order.getTrackingCode(),
                order.getCreatedAt(),
                order.getItems().stream().map(OrderItemResponse::from).toList(),
                order.getPayment() != null ? PaymentResponse.from(order.getPayment()) : null
        );
    }
}