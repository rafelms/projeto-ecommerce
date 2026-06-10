package com.example.ecommerce_api.controller;

import com.example.ecommerce_api.config.security.AuthUtils;
import com.example.ecommerce_api.dto.request.AddressRequest;
import com.example.ecommerce_api.dto.request.ChangePasswordRequest;
import com.example.ecommerce_api.dto.request.UpdateProfileRequest;
import com.example.ecommerce_api.dto.response.AddressResponse;
import com.example.ecommerce_api.dto.response.SavedPaymentMethodResponse;
import com.example.ecommerce_api.dto.response.UserProfileResponse;
import com.example.ecommerce_api.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final AuthUtils authUtils;

    // ── Perfil ──────────────────────────────────────────────────────

    // GET /api/user/profile
    @GetMapping("/profile")
    public ResponseEntity<UserProfileResponse> getProfile(HttpServletRequest request) {
        return ResponseEntity.ok(userService.getProfile(authUtils.extractUserIdFromRequest(request)));
    }

    // PUT /api/user/profile
    @PutMapping("/profile")
    public ResponseEntity<UserProfileResponse> updateProfile(
            HttpServletRequest request,
            @RequestBody @Valid UpdateProfileRequest body
    ) {
        return ResponseEntity.ok(
                userService.updateProfile(authUtils.extractUserIdFromRequest(request), body)
        );
    }

    // PATCH /api/user/profile/password
    @PatchMapping("/profile/password")
    public ResponseEntity<Void> changePassword(
            HttpServletRequest request,
            @RequestBody @Valid ChangePasswordRequest body
    ) {
        userService.changePassword(authUtils.extractUserIdFromRequest(request), body);
        return ResponseEntity.noContent().build();
    }

    // PATCH /api/user/profile/privacy
    @PatchMapping("/profile/privacy")
    public ResponseEntity<UserProfileResponse> acceptPrivacy(HttpServletRequest request) {
        return ResponseEntity.ok(
                userService.acceptPrivacyPolicy(authUtils.extractUserIdFromRequest(request))
        );
    }

    // ── Endereços ───────────────────────────────────────────────────

    // GET /api/user/addresses
    @GetMapping("/addresses")
    public ResponseEntity<List<AddressResponse>> getAddresses(HttpServletRequest request) {
        return ResponseEntity.ok(
                userService.getAddresses(authUtils.extractUserIdFromRequest(request))
        );
    }

    // POST /api/user/addresses
    @PostMapping("/addresses")
    public ResponseEntity<AddressResponse> addAddress(
            HttpServletRequest request,
            @RequestBody @Valid AddressRequest body
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userService.addAddress(authUtils.extractUserIdFromRequest(request), body));
    }

    // PUT /api/user/addresses/{id}
    @PutMapping("/addresses/{id}")
    public ResponseEntity<AddressResponse> updateAddress(
            HttpServletRequest request,
            @PathVariable Long id,
            @RequestBody @Valid AddressRequest body
    ) {
        return ResponseEntity.ok(
                userService.updateAddress(authUtils.extractUserIdFromRequest(request), id, body)
        );
    }

    // DELETE /api/user/addresses/{id}
    @DeleteMapping("/addresses/{id}")
    public ResponseEntity<Void> deleteAddress(HttpServletRequest request, @PathVariable Long id) {
        userService.deleteAddress(authUtils.extractUserIdFromRequest(request), id);
        return ResponseEntity.noContent().build();
    }

    // ── Métodos de Pagamento Salvos ─────────────────────────────────

    // GET /api/user/payment-methods
    @GetMapping("/payment-methods")
    public ResponseEntity<List<SavedPaymentMethodResponse>> getPaymentMethods(
            HttpServletRequest request
    ) {
        return ResponseEntity.ok(
                userService.getSavedPaymentMethods(authUtils.extractUserIdFromRequest(request))
        );
    }

    // DELETE /api/user/payment-methods/{id}
    @DeleteMapping("/payment-methods/{id}")
    public ResponseEntity<Void> deletePaymentMethod(
            HttpServletRequest request,
            @PathVariable Long id
    ) {
        userService.deleteSavedPaymentMethod(authUtils.extractUserIdFromRequest(request), id);
        return ResponseEntity.noContent().build();
    }

    // PATCH /api/user/payment-methods/{id}/default
    @PatchMapping("/payment-methods/{id}/default")
    public ResponseEntity<SavedPaymentMethodResponse> setDefaultPaymentMethod(
            HttpServletRequest request,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                userService.setDefaultPaymentMethod(authUtils.extractUserIdFromRequest(request), id)
        );
    }
}