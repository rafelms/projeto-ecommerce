package com.example.ecommerce_api.service;

import com.example.ecommerce_api.dto.response.DashboardResponse;
import com.example.ecommerce_api.repository.CartItemRepository;
import com.example.ecommerce_api.repository.OrderRepository;
import com.example.ecommerce_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AdminDashboardService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final CartItemRepository cartItemRepository;

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard() {
        LocalDateTime now = LocalDateTime.now();

        return new DashboardResponse(
                // Pedidos
                orderRepository.count(),
                orderRepository.countPendingOrders(),
                orderRepository.countOrdersToday(),

                // Receita
                orderRepository.sumTotalRevenue(),
                orderRepository.sumRevenuToday(),

                // Carrinhos
                cartItemRepository.countActiveCartsNow(now),
                orderRepository.countTotalItemsInCarts(),
                cartItemRepository.countAbandonedCarts(now),

                // Clientes
                userRepository.count(),
                userRepository.countNewCustomersToday()
        );
    }
}