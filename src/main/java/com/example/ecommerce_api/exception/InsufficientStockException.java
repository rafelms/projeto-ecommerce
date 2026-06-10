package com.example.ecommerce_api.exception;

public class InsufficientStockException extends BusinessException {
    public InsufficientStockException(String productName) {
        super("Estoque insuficiente para o produto: " + productName);
    }
}
