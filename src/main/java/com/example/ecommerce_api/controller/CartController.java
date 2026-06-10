package com.example.ecommerce_api.controller;

import com.example.ecommerce_api.config.security.AuthUtils;
import com.example.ecommerce_api.dto.request.AddCartItemRequest;
import com.example.ecommerce_api.dto.response.CartItemResponse;
import com.example.ecommerce_api.service.CartService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final AuthUtils authUtils;

    @GetMapping
    public ResponseEntity<List<CartItemResponse>> getCart(HttpServletRequest request) {
        return ResponseEntity.ok(cartService.getCart(authUtils.extractUserIdFromRequest(request)));
    }

    @PostMapping("/items")
    public ResponseEntity<CartItemResponse> addItem(
            HttpServletRequest request,
            @RequestBody @Valid AddCartItemRequest body
    ) {
        return ResponseEntity.ok(
                cartService.addOrUpdateItem(
                        authUtils.extractUserIdFromRequest(request),
                        body.productId(),
                        body.quantity()
                )
        );
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<Void> removeItem(HttpServletRequest request, @PathVariable Long productId) {
        cartService.removeItem(authUtils.extractUserIdFromRequest(request), productId);
        return ResponseEntity.noContent().build();
    }
}