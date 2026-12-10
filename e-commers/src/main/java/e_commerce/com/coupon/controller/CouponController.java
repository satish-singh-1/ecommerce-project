package e_commerce.com.coupon.controller;

import e_commerce.com.common.response.ApiResponse;
import e_commerce.com.coupon.dto.CouponRequest;
import e_commerce.com.coupon.dto.CouponResponse;
import e_commerce.com.coupon.dto.CouponValidationResponse;
import e_commerce.com.coupon.service.CouponService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/coupons")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    /** Create a coupon — ADMIN ONLY */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CouponResponse>> createCoupon(
            @Valid @RequestBody CouponRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        true,
                        "Coupon created successfully",
                        couponService.createCoupon(request)
                ));
    }

    /** Get all coupons — ADMIN ONLY */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<CouponResponse>>> getAllCoupons() {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Coupons fetched successfully",
                        couponService.getAllCoupons()
                )
        );
    }

    /** Delete a coupon — ADMIN ONLY */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteCoupon(@PathVariable Long id) {
        couponService.deleteCoupon(id);
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Coupon deleted successfully",
                        null
                )
        );
    }

    /** Validate a coupon against an order amount */
    @GetMapping("/validate")
    public ResponseEntity<ApiResponse<CouponValidationResponse>> validateCoupon(
            @RequestParam String code,
            @RequestParam BigDecimal orderAmount
    ) {
        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Coupon is valid",
                        couponService.validateCoupon(code, orderAmount)
                )
        );
    }
}
