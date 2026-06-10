package com.example.ecommerce_api.controller.admin;

import com.example.ecommerce_api.dto.request.AdminProductRequest;
import com.example.ecommerce_api.dto.response.PageResponse;
import com.example.ecommerce_api.dto.response.ProductDetailResponse;
import com.example.ecommerce_api.service.AdminProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/products")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminProductController {

    private final AdminProductService adminProductService;

    // GET /api/admin/products?search=&page=0&size=20
    @GetMapping
    public ResponseEntity<PageResponse<ProductDetailResponse>> findAll(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(adminProductService.findAll(search, page, size));
    }

    // POST /api/admin/products
    @PostMapping
    public ResponseEntity<ProductDetailResponse> create(
            @RequestBody @Valid AdminProductRequest body
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminProductService.create(body));
    }

    // PUT /api/admin/products/{id}
    @PutMapping("/{id}")
    public ResponseEntity<ProductDetailResponse> update(
            @PathVariable Long id,
            @RequestBody @Valid AdminProductRequest body
    ) {
        return ResponseEntity.ok(adminProductService.update(id, body));
    }

    // PATCH /api/admin/products/{id}/toggle
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<Void> toggleActive(@PathVariable Long id) {
        adminProductService.toggleActive(id);
        return ResponseEntity.noContent().build();
    }
}