package com.example.ecommerce_api.repository;

import com.example.ecommerce_api.domain.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

    @Query("""
    SELECT u FROM User u
    WHERE u.role = 'CUSTOMER'
    AND (
        :search IS NULL
        OR LOWER(u.name)  LIKE LOWER(CONCAT('%', :search, '%'))
        OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%'))
        OR CAST(u.id AS string) LIKE CONCAT('%', :search, '%')
    )
""")
    Page<User> findCustomersWithSearch(@Param("search") String search, Pageable pageable);

    // Contagem de novos clientes hoje
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = 'CUSTOMER' AND DATE(u.createdAt) = CURRENT_DATE")
    long countNewCustomersToday();
}

