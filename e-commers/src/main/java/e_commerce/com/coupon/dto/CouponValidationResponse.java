package e_commerce.com.coupon.dto;

import e_commerce.com.common.enums.CouponType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class CouponValidationResponse {
    private String code;
    private CouponType discountType;
    private BigDecimal originalAmount;
    private BigDecimal discountAmount;
    private BigDecimal finalAmount;
}
