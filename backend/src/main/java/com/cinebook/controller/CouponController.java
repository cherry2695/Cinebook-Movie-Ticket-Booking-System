package com.cinebook.controller;

import com.cinebook.dto.coupon.CouponDto;
import com.cinebook.dto.coupon.CouponValidateRequest;
import com.cinebook.dto.coupon.CouponValidationResponse;
import com.cinebook.service.CouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coupons")
@RequiredArgsConstructor
@Tag(name = "Coupons", description = "Promotional coupon listing and server-side validation APIs")
public class CouponController {

    private final CouponService couponService;

    @GetMapping("/active")
    @Operation(summary = "List currently active promotional coupons")
    public ResponseEntity<List<CouponDto>> getActiveCoupons() {
        return ResponseEntity.ok(couponService.getActiveCoupons());
    }

    @PostMapping("/validate")
    @Operation(summary = "Validate a coupon code against server-computed order total")
    public ResponseEntity<CouponValidationResponse> validateCoupon(@Valid @RequestBody CouponValidateRequest request) {
        return ResponseEntity.ok(couponService.validateCoupon(request));
    }
}
