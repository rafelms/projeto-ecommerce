package com.example.ecommerce_api.repository;

import com.example.ecommerce_api.domain.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUserId(Long userId);
    Optional<CartItem> findByUserIdAndProductId(Long userId, Long productId);

    // Para o job de limpeza de carrinho expirado
    @Query("SELECT c FROM CartItem c WHERE c.expiresAt < :now")
    List<CartItem> findAllExpired(@Param("now") LocalDateTime now);

    void deleteByUserId(Long userId);

    @Query("SELECT COUNT(DISTINCT c.user.id) FROM CartItem c WHERE c.expiresAt >= :now")
    long countActiveCartsNow(@Param("now") LocalDateTime now);

    @Query("SELECT COUNT(DISTINCT c.user.id) FROM CartItem c WHERE c.expiresAt < :now")
    long countAbandonedCarts(@Param("now") LocalDateTime now);
}