package com.example.ecommerce_api.service;

import com.example.ecommerce_api.domain.entity.Coupon;
import com.example.ecommerce_api.domain.enums.CouponType;
import com.example.ecommerce_api.dto.response.CouponValidationResponse;
import com.example.ecommerce_api.exception.BusinessException;
import com.example.ecommerce_api.repository.CouponRepository;
import com.example.ecommerce_api.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CouponService {

    private final CouponRepository couponRepository;
    private final OrderRepository orderRepository;

    @Transactional(readOnly = true)
    public CouponValidationResponse validate(String code, Long userId, BigDecimal subtotal) {
        Coupon coupon = couponRepository.findByCodeAndIsActiveTrue(code.toUpperCase().trim())
                .orElseThrow(() -> new BusinessException("Cupom inválido ou expirado."));

        LocalDateTime now = LocalDateTime.now();

        // Validade temporal
        if (now.isBefore(coupon.getValidFrom())) {
            throw new BusinessException("Este cupom ainda não está válido.");
        }
        if (coupon.getValidUntil() != null && now.isAfter(coupon.getValidUntil())) {
            throw new BusinessException("Este cupom expirou.");
        }

        // Limite global de usos
        if (coupon.getMaxUses() != null && coupon.getUsesCount() >= coupon.getMaxUses()) {
            throw new BusinessException("Este cupom atingiu o limite de utilizações.");
        }

        // Pedido mínimo
        if (coupon.getMinOrderAmount() != null && subtotal.compareTo(coupon.getMinOrderAmount()) < 0) {
            throw new BusinessException(
                    "Pedido mínimo de R$ " + coupon.getMinOrderAmount() + " para usar este cupom."
            );
        }

        // Limite por usuário
        long userUsages = orderRepository.countCouponUsageByUser(userId, coupon.getId());
        if (userUsages >= coupon.getMaxUsesPerUser()) {
            throw new BusinessException("Você já utilizou este cupom o número máximo de vezes.");
        }

        BigDecimal discount = calculateDiscount(coupon, subtotal);

        return CouponValidationResponse.builder()
                .code(coupon.getCode())
                .type(coupon.getType())
                .discountAmount(discount)
                .freeShipping(coupon.getType() == CouponType.FREE_SHIPPING)
                .build();
    }

    @Transactional
    public void incrementUsage(Coupon coupon) {
        coupon.setUsesCount(coupon.getUsesCount() + 1);
        couponRepository.save(coupon);
    }

    private BigDecimal calculateDiscount(Coupon coupon, BigDecimal subtotal) {
        return switch (coupon.getType()) {
            case PERCENTAGE -> subtotal
                    .multiply(coupon.getValue())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

            case FIXED_AMOUNT -> coupon.getValue().min(subtotal); // desconto não ultrapassa o subtotal

            case FREE_SHIPPING -> BigDecimal.ZERO; // desconto aplicado no frete, não no subtotal
        };
    }
}