package e_commerce.com.coupon.service;

import e_commerce.com.coupon.dto.CouponRequest;
import e_commerce.com.coupon.dto.CouponResponse;
import e_commerce.com.coupon.dto.CouponValidationResponse;

import java.math.BigDecimal;
import java.util.List;

public interface CouponService {

    CouponResponse createCoupon(CouponRequest request);

    List<CouponResponse> getAllCoupons();

    void deleteCoupon(Long id);

    CouponValidationResponse validateCoupon(String code, BigDecimal orderAmount);

    BigDecimal applyCoupon(String code, BigDecimal orderAmount);
}
