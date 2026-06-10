package com.example.ecommerce_api.controller.admin;

import com.example.ecommerce_api.dto.request.UpdateOrderStatusRequest;
import com.example.ecommerce_api.dto.response.AdminOrderResponse;
import com.example.ecommerce_api.dto.response.PageResponse;
import com.example.ecommerce_api.service.AdminOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminOrderController {

    private final AdminOrderService adminOrderService;

    // GET /api/admin/orders?search=&status=PENDING&page=0&size=20
    @GetMapping
    public ResponseEntity<PageResponse<AdminOrderResponse>> findAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(adminOrderService.findAll(search, status, page, size));
    }

    // GET /api/admin/orders/{id}
    @GetMapping("/{id}")
    public ResponseEntity<AdminOrderResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(adminOrderService.findById(id));
    }

    // PATCH /api/admin/orders/{id}/status
    @PatchMapping("/{id}/status")
    public ResponseEntity<AdminOrderResponse> updateStatus(
            @PathVariable Long id,
            @RequestBody @Valid UpdateOrderStatusRequest body
    ) {
        return ResponseEntity.ok(adminOrderService.updateStatus(id, body));
    }
}