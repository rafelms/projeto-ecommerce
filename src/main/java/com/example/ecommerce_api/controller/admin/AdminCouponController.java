package com.example.ecommerce_api.controller.admin;

import com.example.ecommerce_api.dto.request.CouponRequest;
import com.example.ecommerce_api.dto.response.AdminCouponResponse;
import com.example.ecommerce_api.dto.response.PageResponse;
import com.example.ecommerce_api.service.AdminCouponService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/coupons")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminCouponController {

    private final AdminCouponService adminCouponService;

    // GET /api/admin/coupons?search=&active=true&page=0&size=20
    @GetMapping
    public ResponseEntity<PageResponse<AdminCouponResponse>> findAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(adminCouponService.findAll(search, active, page, size));
    }

    // GET /api/admin/coupons/{id}
    @GetMapping("/{id}")
    public ResponseEntity<AdminCouponResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(adminCouponService.findById(id));
    }

    // POST /api/admin/coupons
    @PostMapping
    public ResponseEntity<AdminCouponResponse> create(@RequestBody @Valid CouponRequest body) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminCouponService.create(body));
    }

    // PUT /api/admin/coupons/{id}
    @PutMapping("/{id}")
    public ResponseEntity<AdminCouponResponse> update(
            @PathVariable Long id,
            @RequestBody @Valid CouponRequest body
    ) {
        return ResponseEntity.ok(adminCouponService.update(id, body));
    }

    // PATCH /api/admin/coupons/{id}/toggle
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<Void> toggleActive(@PathVariable Long id) {
        adminCouponService.toggleActive(id);
        return ResponseEntity.noContent().build();
    }
}