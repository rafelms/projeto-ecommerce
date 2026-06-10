package com.example.ecommerce_api.controller.admin;

import com.example.ecommerce_api.dto.request.CategoryRequest;
import com.example.ecommerce_api.dto.response.CategoryResponse;
import com.example.ecommerce_api.service.AdminCategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/categories")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminCategoryController {

    private final AdminCategoryService adminCategoryService;

    // GET /api/admin/categories
    @GetMapping
    public ResponseEntity<List<CategoryResponse>> findAll() {
        return ResponseEntity.ok(adminCategoryService.findAll());
    }

    // POST /api/admin/categories
    @PostMapping
    public ResponseEntity<CategoryResponse> create(@RequestBody @Valid CategoryRequest body) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminCategoryService.create(body));
    }

    // PUT /api/admin/categories/{id}
    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> update(
            @PathVariable Long id,
            @RequestBody @Valid CategoryRequest body
    ) {
        return ResponseEntity.ok(adminCategoryService.update(id, body));
    }

    // DELETE /api/admin/categories/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        adminCategoryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}