package com.example.ecommerce_api.controller;

import com.example.ecommerce_api.dto.request.ProductFilterRequest;
import com.example.ecommerce_api.dto.response.PageResponse;
import com.example.ecommerce_api.dto.response.ProductDetailResponse;
import com.example.ecommerce_api.dto.response.ProductSummaryResponse;
import com.example.ecommerce_api.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    // GET /api/products?search=&categoryId=&minPrice=&maxPrice=&onSale=&sortBy=&page=&size=
    @GetMapping
    public ResponseEntity<PageResponse<ProductSummaryResponse>> findAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Boolean onSale,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        ProductFilterRequest filter = new ProductFilterRequest(
                search, categoryId, minPrice, maxPrice, onSale, sortBy, page, size
        );
        return ResponseEntity.ok(productService.findWithFilters(filter));
    }

    // GET /api/products/on-sale
    @GetMapping("/on-sale")
    public ResponseEntity<PageResponse<ProductSummaryResponse>> findOnSale(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(productService.findOnSale(page, size));
    }

    // GET /api/products/{slug}
    @GetMapping("/{slug}")
    public ResponseEntity<ProductDetailResponse> findBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(productService.findBySlug(slug));
    }
}
