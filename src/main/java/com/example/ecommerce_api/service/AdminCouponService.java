package com.example.ecommerce_api.service;

import com.example.ecommerce_api.domain.entity.Coupon;
import com.example.ecommerce_api.domain.enums.CouponType;
import com.example.ecommerce_api.dto.request.CouponRequest;
import com.example.ecommerce_api.dto.response.AdminCouponResponse;
import com.example.ecommerce_api.dto.response.PageResponse;
import com.example.ecommerce_api.exception.BusinessException;
import com.example.ecommerce_api.exception.ResourceNotFoundException;
import com.example.ecommerce_api.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminCouponService {

    private final CouponRepository couponRepository;

    @Transactional(readOnly = true)
    public PageResponse<AdminCouponResponse> findAll(String search, Boolean active, int page, int size) {
        var pageable = PageRequest.of(page, size, Sort.by("validFrom").descending());

        return PageResponse.from(
                couponRepository.findWithFilters(
                        (search != null && !search.isBlank()) ? search.trim() : null,
                        active,
                        pageable
                ).map(AdminCouponResponse::from)
        );
    }

    @Transactional(readOnly = true)
    public AdminCouponResponse findById(Long couponId) {
        return AdminCouponResponse.from(
                couponRepository.findById(couponId)
                        .orElseThrow(() -> new ResourceNotFoundException("Cupom", couponId))
        );
    }

    @Transactional
    public AdminCouponResponse create(CouponRequest request) {
        String code = request.code().toUpperCase().trim();

        // Código deve ser único globalmente
        if (couponRepository.existsByCode(code)) {
            throw new BusinessException("Já existe um cupom ativo com o código: " + code);
        }

        // PERCENTAGE não pode ter valor > 100
        if (parseCouponType(request.type()) == CouponType.PERCENTAGE
                && request.value().doubleValue() > 100) {
            throw new BusinessException("Desconto percentual não pode ser maior que 100%.");
        }

        // Valida intervalo de datas
        if (request.validUntil() != null
                && request.validUntil().isBefore(request.validFrom())) {
            throw new BusinessException("Data de expiração deve ser posterior à data de início.");
        }

        Coupon coupon = Coupon.builder()
                .code(code)
                .type(parseCouponType(request.type()))
                .value(request.value())
                .minOrderAmount(request.minOrderAmount())
                .maxUses(request.maxUses())
                .usesCount(0)
                .maxUsesPerUser(request.maxUsesPerUser() != null ? request.maxUsesPerUser() : 1)
                .isActive(request.isActive())
                .validFrom(request.validFrom())
                .validUntil(request.validUntil())
                .build();

        return AdminCouponResponse.from(couponRepository.save(coupon));
    }

    @Transactional
    public AdminCouponResponse update(Long couponId, CouponRequest request) {
        Coupon coupon = couponRepository.findById(couponId)
                .orElseThrow(() -> new ResourceNotFoundException("Cupom", couponId));

        String code = request.code().toUpperCase().trim();

        // Valida código único ignorando o próprio cupom
        if (!coupon.getCode().equals(code) && couponRepository.existsByCode(code)) {
            throw new BusinessException("Já existe um cupom com o código: " + code);
        }

        if (parseCouponType(request.type()) == CouponType.PERCENTAGE
                && request.value().doubleValue() > 100) {
            throw new BusinessException("Desconto percentual não pode ser maior que 100%.");
        }

        if (request.validUntil() != null
                && request.validUntil().isBefore(request.validFrom())) {
            throw new BusinessException("Data de expiração deve ser posterior à data de início.");
        }

        coupon.setCode(code);
        coupon.setType(parseCouponType(request.type()));
        coupon.setValue(request.value());
        coupon.setMinOrderAmount(request.minOrderAmount());
        coupon.setMaxUses(request.maxUses());
        coupon.setMaxUsesPerUser(request.maxUsesPerUser() != null ? request.maxUsesPerUser() : 1);
        coupon.setActive(request.isActive());
        coupon.setValidFrom(request.validFrom());
        coupon.setValidUntil(request.validUntil());

        log.info("[AdminCouponService] Cupom {} atualizado.", couponId);
        return AdminCouponResponse.from(couponRepository.save(coupon));
    }

    @Transactional
    public void toggleActive(Long couponId) {
        Coupon coupon = couponRepository.findById(couponId)
                .orElseThrow(() -> new ResourceNotFoundException("Cupom", couponId));

        // Soft toggle — não deleta fisicamente
        coupon.setActive(!coupon.isActive());
        couponRepository.save(coupon);

        log.info("[AdminCouponService] Cupom {} — isActive: {}", couponId, coupon.isActive());
    }

    // ---------------------------------------------------------------
    // Helper — converte String para enum com mensagem clara
    // ---------------------------------------------------------------
    private CouponType parseCouponType(String type) {
        try {
            return CouponType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessException(
                    "Tipo de cupom inválido: " + type + ". Use: PERCENTAGE, FIXED_AMOUNT ou FREE_SHIPPING"
            );
        }
    }
}