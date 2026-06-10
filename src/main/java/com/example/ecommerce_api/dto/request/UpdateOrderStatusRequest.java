package com.example.ecommerce_api.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateOrderStatusRequest(

        // ORDER status: PENDING | CONFIRMED | PROCESSING | SHIPPED | DELIVERED | CANCELLED | REFUNDED
        String orderStatus,

        // PAYMENT status: AWAITING | PENDING | APPROVED | REJECTED | CANCELLED | REFUNDED
        String paymentStatus,

        // Código de rastreio — obrigatório ao mudar status para SHIPPED
        String trackingCode
) {}