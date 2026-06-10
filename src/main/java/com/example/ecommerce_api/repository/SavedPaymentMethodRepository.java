package com.example.ecommerce_api.repository;

import com.example.ecommerce_api.domain.entity.SavedPaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SavedPaymentMethodRepository extends JpaRepository<SavedPaymentMethod, Long> {
    List<SavedPaymentMethod> findByUserId(Long userId);
    Optional<SavedPaymentMethod> findByIdAndUserId(Long id, Long userId);

    // Busca o metodo padrão atual para resetar antes de definir um novo
    Optional<SavedPaymentMethod> findByUserIdAndIsDefaultTrue(Long userId);
}