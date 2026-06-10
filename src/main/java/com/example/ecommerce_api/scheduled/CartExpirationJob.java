package com.example.ecommerce_api.scheduled;

import com.example.ecommerce_api.domain.entity.CartItem;
import com.example.ecommerce_api.domain.entity.Product;
import com.example.ecommerce_api.repository.CartItemRepository;
import com.example.ecommerce_api.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class CartExpirationJob {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    // Roda a cada 5 minutos
    @Scheduled(fixedRateString = "300000")
    @Transactional
    public void releaseExpiredReservations() {
        List<CartItem> expired = cartItemRepository.findAllExpired(LocalDateTime.now());

        if (expired.isEmpty()) return;

        log.info("[CartExpirationJob] Liberando {} reservas expiradas.", expired.size());

        for (CartItem item : expired) {
            Product product = item.getProduct();
            int newReserved = Math.max(0, product.getReservedQuantity() - item.getQuantity());
            product.setReservedQuantity(newReserved);
            productRepository.save(product);
        }

        cartItemRepository.deleteAll(expired);
        log.info("[CartExpirationJob] Reservas liberadas com sucesso.");
    }
}