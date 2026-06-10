package com.example.ecommerce_api.controller;

import com.example.ecommerce_api.config.security.AuthUtils;
import com.example.ecommerce_api.dto.request.CheckoutRequest;
import com.example.ecommerce_api.dto.response.OrderResponse;
import com.example.ecommerce_api.dto.response.PageResponse;
import com.example.ecommerce_api.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final AuthUtils authUtils;

    // POST /api/orders/checkout
    @PostMapping("/checkout")
    public ResponseEntity<OrderResponse> checkout(
            HttpServletRequest request,
            @RequestBody @Valid CheckoutRequest body
    ) {
        Long userId = authUtils.extractUserIdFromRequest(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.checkout(userId, body));
    }

    // GET /api/orders?page=0&size=10
    @GetMapping
    public ResponseEntity<PageResponse<OrderResponse>> myOrders(
            HttpServletRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Long userId = authUtils.extractUserIdFromRequest(request);
        return ResponseEntity.ok(orderService.findByUser(userId, page, size));
    }

    // GET /api/orders/{id}
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> findById(
            HttpServletRequest request,
            @PathVariable Long id
    ) {
        Long userId = authUtils.extractUserIdFromRequest(request);
        return ResponseEntity.ok(orderService.findByIdAndUser(id, userId));
    }
}
