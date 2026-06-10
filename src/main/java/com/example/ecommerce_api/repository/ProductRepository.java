package com.example.ecommerce_api.repository;

import com.example.ecommerce_api.domain.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findBySlug(String slug);

    // Busca com JOIN FETCH para evitar N+1 nas imagens
    @Query("""
                SELECT DISTINCT p FROM Product p
                LEFT JOIN FETCH p.images
                LEFT JOIN FETCH p.category
                WHERE p.slug = :slug AND p.isActive = true
            """)
    Optional<Product> findBySlugWithImages(@Param("slug") String slug);

    @Query("""
                SELECT p FROM Product p
                WHERE p.isActive = true
                AND (:categoryId IS NULL OR p.category.id = :categoryId)
                AND (:minPrice IS NULL OR p.price >= :minPrice)
                AND (:maxPrice IS NULL OR p.price <= :maxPrice)
                AND (:search IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')))
                AND (:onSale IS NULL OR :onSale = false OR p.promotionalPrice IS NOT NULL)
            """)
    Page<Product> findWithFilters(
            @Param("categoryId") Long categoryId,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("search") String search,
            @Param("onSale") Boolean onSale,
            Pageable pageable
    );

    Page<Product> findByPromotionalPriceIsNotNullAndIsActiveTrue(Pageable pageable);

    boolean existsBySku(String sku);

    boolean existsBySlug(String slug);

    boolean existsByCategoryId(Long categoryId);
}
