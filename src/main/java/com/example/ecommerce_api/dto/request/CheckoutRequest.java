package com.example.ecommerce_api.dto.request;

import jakarta.validation.constraints.NotNull;

public record CheckoutRequest(

        @NotNull(message = "Endereço de entrega é obrigatório.")
        Long shippingAddressId,

        @NotNull(message = "Método de pagamento é obrigatório.")
        String paymentMethod,   // PIX | BOLETO | CREDIT_CARD

        // Opcional — cupom de desconto
        String couponCode,

        // Necessário apenas para CREDIT_CARD
        Integer installments,
        String cardToken        // token do gateway, nunca dados brutos
) {}
