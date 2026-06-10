package com.example.ecommerce_api.dto.response;

import java.math.BigDecimal;

public record DashboardResponse(
        // Pedidos
        long totalOrders,
        long pendingOrders,
        long ordersToday,

        // Receita
        BigDecimal totalRevenue,
        BigDecimal revenueToday,

        // Carrinhos
        long activeCartsCount,
        long itemsInCarts,
        long abandonedCartsCount,

        // Clientes
        long totalCustomers,
        long newCustomersToday
) {}