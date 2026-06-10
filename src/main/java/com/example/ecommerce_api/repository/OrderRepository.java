package com.example.ecommerce_api.repository;

import com.example.ecommerce_api.domain.entity.Order;
import com.example.ecommerce_api.domain.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    Page<Order> findByUserId(Long userId, Pageable pageable);

    Page<Order> findAllByOrderByCreatedAtDesc(Pageable pageable);

    // Dashboard: volume em carrinhos
    @Query("SELECT COALESCE(SUM(c.quantity), 0) FROM CartItem c")
    Long countTotalItemsInCarts();

    @Query("""
                SELECT COUNT(oc) FROM OrderCoupon oc
                WHERE oc.order.user.id = :userId
                AND oc.coupon.id = :couponId
                AND oc.order.status NOT IN ('CANCELLED', 'REFUNDED')
            """)
    long countCouponUsageByUser(@Param("userId") Long userId, @Param("couponId") Long couponId);

    Optional<Order> findByIdAndUserId(Long orderId, Long userId);

    @Query("SELECT COUNT(o) FROM Order o WHERE DATE(o.createdAt) = CURRENT_DATE")
    long countOrdersToday();

    @Query("SELECT COALESCE(SUM(o.total), 0) FROM Order o WHERE o.paymentStatus = 'PAID'")
    BigDecimal sumTotalRevenue();

    @Query("""
                SELECT COALESCE(SUM(o.total), 0) FROM Order o
                WHERE o.paymentStatus = 'PAID'
                AND DATE(o.createdAt) = CURRENT_DATE
            """)
    BigDecimal sumRevenuToday();

    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = 'PENDING'")
    long countPendingOrders();

    // Listagem admin com filtros
    @Query("""
                SELECT o FROM Order o
                JOIN FETCH o.user
                WHERE (:status IS NULL OR o.status = :status)
                AND (:search IS NULL
                    OR LOWER(o.user.name)  LIKE LOWER(CONCAT('%', :search, '%'))
                    OR LOWER(o.user.email) LIKE LOWER(CONCAT('%', :search, '%'))
                    OR CAST(o.id AS string) LIKE CONCAT('%', :search, '%')
                )
            """)
    Page<Order> findAllWithFilters(
            @Param("status") OrderStatus status,
            @Param("search") String search,
            Pageable pageable
    );

    // Carrinhos abandonados = itens expirados que nunca viraram pedido
    @Query("SELECT COUNT(DISTINCT c.user.id) FROM CartItem c WHERE c.expiresAt < :now")
    long countAbandonedCarts(@Param("now") LocalDateTime now);

    long countByUserId(Long userId);
}
