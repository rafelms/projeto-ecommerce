package com.example.ecommerce_api.service;

import com.example.ecommerce_api.domain.entity.CartItem;
import com.example.ecommerce_api.domain.entity.Product;
import com.example.ecommerce_api.domain.entity.User;
import com.example.ecommerce_api.dto.response.CartItemResponse;
import com.example.ecommerce_api.exception.BusinessException;
import com.example.ecommerce_api.exception.InsufficientStockException;
import com.example.ecommerce_api.exception.ResourceNotFoundException;
import com.example.ecommerce_api.repository.CartItemRepository;
import com.example.ecommerce_api.repository.ProductRepository;
import com.example.ecommerce_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Value("${app.cart.reservation-minutes:30}")
    private int reservationMinutes;

    // ---------------------------------------------------------------
    // Adicionar ou atualizar item no carrinho
    // ---------------------------------------------------------------
    @Transactional
    public CartItemResponse addOrUpdateItem(Long userId, Long productId, int requestedQty) {
        if (requestedQty <= 0) {
            throw new BusinessException("A quantidade deve ser maior que zero.");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Produto", productId));

        if (!product.isActive()) {
            throw new BusinessException("Produto indisponível: " + product.getName());
        }

        // Verifica se já existe item deste produto no carrinho do usuário
        CartItem cartItem = cartItemRepository
                .findByUserIdAndProductId(userId, productId)
                .orElse(null);

        // Quantidade já reservada por este usuário para este produto
        int currentReserved = (cartItem != null) ? cartItem.getQuantity() : 0;

        // Delta entre o que foi pedido e o que já está reservado
        // Pode ser positivo (aumentou qty) ou negativo (reduziu qty)
        int additionalNeeded = requestedQty - currentReserved;

        // Só verifica estoque se está aumentando a quantidade
        if (additionalNeeded > 0 && product.getAvailableStock() < additionalNeeded) {
            throw new InsufficientStockException(product.getName());
        }

        LocalDateTime now = LocalDateTime.now();

        if (cartItem == null) {
            // Novo item — usa getReferenceById para evitar SELECT desnecessário
            User user = userRepository.getReferenceById(userId);

            cartItem = CartItem.builder()
                    .user(user)
                    .product(product)
                    .quantity(requestedQty)
                    .reservedAt(now)
                    .expiresAt(now.plusMinutes(reservationMinutes))
                    .build();
        } else {
            // Atualiza quantidade e renova o tempo de expiração da reserva
            cartItem.setQuantity(requestedQty);
            cartItem.setReservedAt(now);
            cartItem.setExpiresAt(now.plusMinutes(reservationMinutes));
        }

        // Atualiza reserva — Math.max garante que nunca fique negativo
        // caso additionalNeeded seja negativo (redução de quantidade)
        int newReserved = product.getReservedQuantity() + additionalNeeded;
        product.setReservedQuantity(Math.max(0, newReserved));
        productRepository.save(product);

        cartItemRepository.save(cartItem);
        return CartItemResponse.from(cartItem);
    }

    // ---------------------------------------------------------------
    // Remover item do carrinho e liberar reserva
    // ---------------------------------------------------------------
    @Transactional
    public void removeItem(Long userId, Long productId) {
        CartItem cartItem = cartItemRepository
                .findByUserIdAndProductId(userId, productId)
                .orElseThrow(() -> new BusinessException("Item não encontrado no carrinho."));

        releaseReservation(cartItem);
        cartItemRepository.delete(cartItem);
    }

    // ---------------------------------------------------------------
    // Listar itens do carrinho do usuário
    // ---------------------------------------------------------------
    @Transactional(readOnly = true)
    public List<CartItemResponse> getCart(Long userId) {
        return cartItemRepository.findByUserId(userId)
                .stream()
                .map(CartItemResponse::from)
                .toList();
    }

    // ---------------------------------------------------------------
    // Limpar carrinho completo (usado após finalizar pedido)
    // ---------------------------------------------------------------
    @Transactional
    public void clearCart(Long userId) {
        List<CartItem> items = cartItemRepository.findByUserId(userId);
        // Libera reserva de cada item antes de deletar
        items.forEach(this::releaseReservation);
        cartItemRepository.deleteByUserId(userId);
    }

    // ---------------------------------------------------------------
    // Libera a reserva de estoque de um item específico
    // Math.max garante que reservedQuantity nunca fique negativo
    // ---------------------------------------------------------------
    private void releaseReservation(CartItem item) {
        Product product = item.getProduct();
        int newReserved = Math.max(0, product.getReservedQuantity() - item.getQuantity());
        product.setReservedQuantity(newReserved);
        productRepository.save(product);
    }
}