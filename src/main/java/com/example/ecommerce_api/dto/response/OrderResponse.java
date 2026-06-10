package com.example.ecommerce_api.dto.response;

import com.example.ecommerce_api.domain.entity.Order;
import com.example.ecommerce_api.domain.enums.OrderStatus;
import com.example.ecommerce_api.domain.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        OrderStatus status,
        PaymentStatus paymentStatus,
        BigDecimal subtotal,
        BigDecimal shippingCost,
        BigDecimal discountAmount,
        BigDecimal total,
        String trackingCode,
        LocalDateTime createdAt,
        List<OrderItemResponse> items,
        PaymentResponse payment,
        AddressResponse shippingAddress
) {
    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getStatus(),
                order.getPaymentStatus(),
                order.getSubtotal(),
                order.getShippingCost(),
                order.getDiscountAmount(),
                order.getTotal(),
                order.getTrackingCode(),
                order.getCreatedAt(),
                order.getItems().stream().map(OrderItemResponse::from).toList(),
                order.getPayment() != null ? PaymentResponse.from(order.getPayment()) : null,
                order.getShippingAddress() != null ? AddressResponse.from(order.getShippingAddress()) : null
        );
    }
}
