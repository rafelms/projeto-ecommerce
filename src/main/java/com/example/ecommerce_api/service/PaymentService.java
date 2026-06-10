package com.example.ecommerce_api.service;

import com.example.ecommerce_api.domain.entity.Order;
import com.example.ecommerce_api.domain.entity.Payment;
import com.example.ecommerce_api.domain.enums.PaymentMethod;
import com.example.ecommerce_api.domain.enums.PaymentStatus;
import com.example.ecommerce_api.dto.request.CheckoutRequest;
import com.example.ecommerce_api.exception.BusinessException;
import com.example.ecommerce_api.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public Payment createPayment(Order order, CheckoutRequest request) {
        PaymentMethod method = parseMethod(request.paymentMethod());

        Payment payment = Payment.builder()
                .order(order)
                .method(method)
                .status(PaymentStatus.PENDING)
                .amount(order.getTotal())
                .build();

        return switch (method) {
            case PIX         -> processPixPayment(payment);
            case BOLETO      -> processBoletoPayment(payment);
            case CREDIT_CARD -> processCreditCardPayment(payment, request);
        };
    }

    private Payment processPixPayment(Payment payment) {
        // Mock — substituir pela integração real com gateway (ex: PagSeguro, MercadoPago)
        payment.setPixKey("00020126580014BR.GOV.BCB.PIX0136" + java.util.UUID.randomUUID());
        payment.setExpiresAt(LocalDateTime.now().plusMinutes(30));
        log.info("[PaymentService] Pix gerado para o pedido {}", payment.getOrder().getId());
        return paymentRepository.save(payment);
    }

    private Payment processBoletoPayment(Payment payment) {
        // Mock — substituir pela integração real
        payment.setBoletoUrl("https://gateway.com/boleto/" + java.util.UUID.randomUUID());
        payment.setBoletoBarcode("34191.79001 01043.510047 91020.150008 1 10010026000");
        payment.setExpiresAt(LocalDateTime.now().plusDays(3));
        log.info("[PaymentService] Boleto gerado para o pedido {}", payment.getOrder().getId());
        return paymentRepository.save(payment);
    }

    private Payment processCreditCardPayment(Payment payment, CheckoutRequest request) {
        if (request.cardToken() == null || request.cardToken().isBlank()) {
            throw new BusinessException("Token do cartão é obrigatório para pagamento com cartão.");
        }
        // Mock — substituir pela integração real com gateway
        payment.setCardLastFour("4242");
        payment.setCardBrand("Visa");
        payment.setInstallments(request.installments() != null ? request.installments() : 1);
        payment.setStatus(PaymentStatus.APPROVED);  // cartão aprova instantaneamente no mock
        payment.setPaidAt(LocalDateTime.now());
        log.info("[PaymentService] Cartão processado para o pedido {}", payment.getOrder().getId());
        return paymentRepository.save(payment);
    }

    private PaymentMethod parseMethod(String method) {
        try {
            return PaymentMethod.valueOf(method.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessException("Método de pagamento inválido: " + method);
        }
    }
}
