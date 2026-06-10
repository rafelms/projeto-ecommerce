package com.example.ecommerce_api.service;

import com.example.ecommerce_api.domain.entity.Order;
import com.example.ecommerce_api.domain.enums.OrderStatus;
import com.example.ecommerce_api.domain.enums.PaymentStatus;
import com.example.ecommerce_api.dto.request.UpdateOrderStatusRequest;
import com.example.ecommerce_api.dto.response.AdminOrderResponse;
import com.example.ecommerce_api.dto.response.PageResponse;
import com.example.ecommerce_api.exception.BusinessException;
import com.example.ecommerce_api.exception.ResourceNotFoundException;
import com.example.ecommerce_api.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminOrderService {

    private final OrderRepository orderRepository;

    @Transactional(readOnly = true)
    public PageResponse<AdminOrderResponse> findAll(String search, String status, int page, int size) {
        var pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        // Converte string de status para enum — null = sem filtro
        OrderStatus orderStatus = null;
        if (status != null && !status.isBlank()) {
            try {
                orderStatus = OrderStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new BusinessException("Status inválido: " + status);
            }
        }

        return PageResponse.from(
                orderRepository.findAllWithFilters(
                        orderStatus,
                        (search != null && !search.isBlank()) ? search.trim() : null,
                        pageable
                ).map(AdminOrderResponse::from)
        );
    }

    @Transactional(readOnly = true)
    public AdminOrderResponse findById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido", orderId));
        return AdminOrderResponse.from(order);
    }

    @Transactional
    public AdminOrderResponse updateStatus(Long orderId, UpdateOrderStatusRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido", orderId));

        // Atualiza status do pedido
        if (request.orderStatus() != null && !request.orderStatus().isBlank()) {
            try {
                OrderStatus newStatus = OrderStatus.valueOf(request.orderStatus().toUpperCase());
                validateStatusTransition(order.getStatus(), newStatus);
                order.setStatus(newStatus);
            } catch (IllegalArgumentException e) {
                throw new BusinessException("Status de pedido inválido: " + request.orderStatus());
            }
        }

        // Atualiza status do pagamento
        if (request.paymentStatus() != null && !request.paymentStatus().isBlank()) {
            try {
                order.setPaymentStatus(PaymentStatus.valueOf(request.paymentStatus().toUpperCase()));
            } catch (IllegalArgumentException e) {
                throw new BusinessException("Status de pagamento inválido: " + request.paymentStatus());
            }
        }

        // Código de rastreio obrigatório ao enviar
        if (order.getStatus() == OrderStatus.SHIPPED) {
            if (request.trackingCode() == null || request.trackingCode().isBlank()) {
                throw new BusinessException("Código de rastreio é obrigatório ao marcar como SHIPPED.");
            }
            order.setTrackingCode(request.trackingCode());
        }

        log.info("[AdminOrderService] Pedido {} atualizado — status: {}, pagamento: {}",
                orderId, order.getStatus(), order.getPaymentStatus());

        return AdminOrderResponse.from(orderRepository.save(order));
    }

    // Impede transições inválidas de status (ex: DELIVERED → PENDING)
    private void validateStatusTransition(OrderStatus current, OrderStatus next) {
        boolean invalid = switch (current) {
            case DELIVERED, CANCELLED, REFUNDED -> true;  // estados finais
            case SHIPPED -> next == OrderStatus.PENDING || next == OrderStatus.CONFIRMED;
            default -> false;
        };

        if (invalid) {
            throw new BusinessException(
                    "Transição de status inválida: " + current + " → " + next
            );
        }
    }
}