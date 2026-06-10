package com.example.ecommerce_api.service;

import com.example.ecommerce_api.domain.entity.*;
import com.example.ecommerce_api.domain.enums.OrderStatus;
import com.example.ecommerce_api.domain.enums.PaymentStatus;
import com.example.ecommerce_api.dto.request.CheckoutRequest;
import com.example.ecommerce_api.dto.response.OrderResponse;
import com.example.ecommerce_api.dto.response.PageResponse;
import com.example.ecommerce_api.exception.BusinessException;
import com.example.ecommerce_api.exception.ResourceNotFoundException;
import com.example.ecommerce_api.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final AddressRepository addressRepository;
    private final CouponRepository couponRepository;
    private final PaymentService paymentService;
    private final CouponService couponService;
    private final ShippingService shippingService;

    // ---------------------------------------------------------------
    // CHECKOUT — conversão atômica carrinho → pedido
    // ---------------------------------------------------------------
    @Transactional
    public OrderResponse checkout(Long userId, CheckoutRequest request) {
        // 1. Valida carrinho
        List<CartItem> cartItems = cartItemRepository.findByUserId(userId);
        if (cartItems.isEmpty()) {
            throw new BusinessException("Carrinho vazio. Adicione produtos antes de finalizar.");
        }

        // 2. Valida endereço
        Address shippingAddress = addressRepository.findByIdAndUserId(
                        request.shippingAddressId(), userId)
                .orElseThrow(() -> new BusinessException("Endereço não encontrado ou não pertence ao usuário."));

        // 3. Verifica e confirma estoque de cada item
        for (CartItem item : cartItems) {
            Product product = item.getProduct();
            // Disponível = físico - reservado por OUTROS (o item atual já está reservado)
            if (product.getStockQuantity() < item.getQuantity()) {
                throw new BusinessException(
                        "Estoque insuficiente para: " + product.getName()
                );
            }
        }

        // 4. Calcula subtotal
        BigDecimal subtotal = cartItems.stream()
                .map(item -> {
                    BigDecimal price = item.getProduct().getPromotionalPrice() != null
                            ? item.getProduct().getPromotionalPrice()
                            : item.getProduct().getPrice();
                    return price.multiply(BigDecimal.valueOf(item.getQuantity()));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 5. Calcula frete
        BigDecimal shippingCost = shippingService
                .calculateShipping(shippingAddress.getZipCode(), subtotal)
                .cost();

        // 6. Aplica cupom (opcional)
        BigDecimal discountAmount = BigDecimal.ZERO;
        Coupon appliedCoupon = null;

        if (request.couponCode() != null && !request.couponCode().isBlank()) {
            var couponResult = couponService.validate(request.couponCode(), userId, subtotal);
            discountAmount = couponResult.discountAmount();

            // Frete grátis
            if (couponResult.freeShipping()) {
                shippingCost = BigDecimal.ZERO;
            }

            appliedCoupon = couponRepository.findByCodeAndIsActiveTrue(request.couponCode())
                    .orElse(null);
        }

        // 7. Calcula total
        BigDecimal total = subtotal.add(shippingCost).subtract(discountAmount);

        // 8. Cria o pedido
        Order order = Order.builder()
                .user(cartItems.get(0).getUser())
                .shippingAddress(shippingAddress)
                .status(OrderStatus.PENDING)
                .paymentStatus(PaymentStatus.AWAITING)
                .subtotal(subtotal)
                .shippingCost(shippingCost)
                .discountAmount(discountAmount)
                .total(total)
                .build();

        orderRepository.save(order);

        // 9. Cria OrderItems + confirma estoque
        for (CartItem item : cartItems) {
            Product product = item.getProduct();
            BigDecimal unitPrice = product.getPromotionalPrice() != null
                    ? product.getPromotionalPrice()
                    : product.getPrice();

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .productName(product.getName())      // snapshot
                    .unitPrice(unitPrice)                // snapshot
                    .quantity(item.getQuantity())
                    .subtotal(unitPrice.multiply(BigDecimal.valueOf(item.getQuantity())))
                    .build();

            orderItemRepository.save(orderItem);

            // Confirma saída do estoque físico e libera reserva
            product.setStockQuantity(product.getStockQuantity() - item.getQuantity());
            product.setReservedQuantity(
                    Math.max(0, product.getReservedQuantity() - item.getQuantity())
            );
            productRepository.save(product);
        }

        // 10. Registra uso do cupom
        if (appliedCoupon != null) {
            couponService.incrementUsage(appliedCoupon);
            OrderCoupon orderCoupon = OrderCoupon.builder()
                    .id(new OrderCouponId(order.getId(), appliedCoupon.getId()))
                    .order(order)
                    .coupon(appliedCoupon)
                    .discountApplied(discountAmount)
                    .build();
            order.getAppliedCoupons().add(orderCoupon);
        }

        // 11. Processa pagamento
        Payment payment = paymentService.createPayment(order, request);

        // Atualiza status do pedido se pagamento com cartão já foi aprovado
        if (payment.getStatus() == PaymentStatus.APPROVED) {
            order.setPaymentStatus(PaymentStatus.APPROVED);
            order.setStatus(OrderStatus.CONFIRMED);
        }

        orderRepository.save(order);

        // 12. Limpa carrinho
        cartItemRepository.deleteByUserId(userId);

        log.info("[OrderService] Pedido {} criado para o usuário {}.", order.getId(), userId);
        return OrderResponse.from(order);
    }

    // ---------------------------------------------------------------
    // Histórico de pedidos do cliente
    // ---------------------------------------------------------------
    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> findByUser(Long userId, int page, int size) {
        var pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return PageResponse.from(
                orderRepository.findByUserId(userId, pageable).map(OrderResponse::from)
        );
    }

    // ---------------------------------------------------------------
    // Detalhe de um pedido (valida que pertence ao usuário)
    // ---------------------------------------------------------------
    @Transactional(readOnly = true)
    public OrderResponse findByIdAndUser(Long orderId, Long userId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido", orderId));
        return OrderResponse.from(order);
    }
}