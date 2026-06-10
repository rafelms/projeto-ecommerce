package com.example.ecommerce_api.repository;

import com.example.ecommerce_api.domain.entity.Coupon;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CouponRepository extends JpaRepository<Coupon, Long> {
    Optional<Coupon> findByCodeAndIsActiveTrue(String code);

    @Query("""
                SELECT c FROM Coupon c
                WHERE (:search IS NULL OR LOWER(c.code) LIKE LOWER(CONCAT('%', :search, '%')))
                AND (:active IS NULL OR c.isActive = :active)
            """)
    Page<Coupon> findWithFilters(
            @Param("search") String search,
            @Param("active") Boolean active,
            Pageable pageable
    );

    boolean existsByCode(String code);
}
