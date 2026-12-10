package e_commerce.com.coupon;

import e_commerce.com.common.enums.CouponType;
import e_commerce.com.common.exception.BadRequestException;
import e_commerce.com.common.exception.DuplicateResourceException;
import e_commerce.com.coupon.dto.CouponRequest;
import e_commerce.com.coupon.dto.CouponResponse;
import e_commerce.com.coupon.dto.CouponValidationResponse;
import e_commerce.com.coupon.entity.Coupon;
import e_commerce.com.coupon.repository.CouponRepository;
import e_commerce.com.coupon.service.CouponServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CouponService Unit Tests")
class CouponServiceImplTest {

    @Mock
    private CouponRepository couponRepository;

    @InjectMocks
    private CouponServiceImpl couponService;

    private Coupon percentageCoupon;
    private Coupon fixedCoupon;

    @BeforeEach
    void setUp() {
        percentageCoupon = Coupon.builder()
                .id(1L)
                .code("SAVE20")
                .discountType(CouponType.PERCENTAGE)
                .discountValue(new BigDecimal("20"))
                .minOrderAmount(new BigDecimal("100"))
                .maxDiscountAmount(new BigDecimal("50"))
                .expiryDate(LocalDateTime.now().plusDays(5))
                .usageLimit(10)
                .usedCount(0)
                .active(true)
                .build();

        fixedCoupon = Coupon.builder()
                .id(2L)
                .code("FLAT30")
                .discountType(CouponType.FIXED_AMOUNT)
                .discountValue(new BigDecimal("30"))
                .active(true)
                .usedCount(0)
                .build();
    }

    @Test
    @DisplayName("createCoupon() - should normalize code and save coupon")
    void createCoupon_Valid_ReturnsCouponResponse() {
        CouponRequest request = new CouponRequest();
        request.setCode("  save20 ");
        request.setDiscountType(CouponType.PERCENTAGE);
        request.setDiscountValue(new BigDecimal("20"));

        given(couponRepository.existsByCodeIgnoreCase("SAVE20")).willReturn(false);
        given(couponRepository.save(any(Coupon.class))).willReturn(percentageCoupon);

        CouponResponse response = couponService.createCoupon(request);

        assertThat(response.getCode()).isEqualTo("SAVE20");
        assertThat(response.getDiscountValue()).isEqualByComparingTo("20");
    }

    @Test
    @DisplayName("createCoupon() - should throw DuplicateResourceException for duplicate code")
    void createCoupon_DuplicateCode_ThrowsException() {
        CouponRequest request = new CouponRequest();
        request.setCode("SAVE20");
        request.setDiscountType(CouponType.PERCENTAGE);
        request.setDiscountValue(new BigDecimal("20"));

        given(couponRepository.existsByCodeIgnoreCase("SAVE20")).willReturn(true);

        assertThatThrownBy(() -> couponService.createCoupon(request))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    @DisplayName("validateCoupon() - should cap percentage discount at maxDiscountAmount")
    void validateCoupon_PercentageCapped_ReturnsCappedDiscount() {
        given(couponRepository.findByCodeIgnoreCase("SAVE20")).willReturn(Optional.of(percentageCoupon));

        CouponValidationResponse response = couponService.validateCoupon("save20", new BigDecimal("500"));

        assertThat(response.getDiscountAmount()).isEqualByComparingTo("50.00");
        assertThat(response.getFinalAmount()).isEqualByComparingTo("450.00");
    }

    @Test
    @DisplayName("applyCoupon() - should increment usedCount and return discount")
    void applyCoupon_Fixed_IncrementsUsage() {
        given(couponRepository.findByCodeIgnoreCase("FLAT30")).willReturn(Optional.of(fixedCoupon));
        given(couponRepository.save(any(Coupon.class))).willReturn(fixedCoupon);

        BigDecimal discount = couponService.applyCoupon("FLAT30", new BigDecimal("100"));

        assertThat(discount).isEqualByComparingTo("30");
        assertThat(fixedCoupon.getUsedCount()).isEqualTo(1);
    }

    @Test
    @DisplayName("validateCoupon() - should throw when order amount below minimum")
    void validateCoupon_BelowMinOrder_ThrowsBadRequest() {
        given(couponRepository.findByCodeIgnoreCase("SAVE20")).willReturn(Optional.of(percentageCoupon));

        assertThatThrownBy(() -> couponService.validateCoupon("SAVE20", new BigDecimal("50")))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Minimum order amount");
    }

    @Test
    @DisplayName("validateCoupon() - should throw when coupon is expired")
    void validateCoupon_Expired_ThrowsBadRequest() {
        percentageCoupon.setExpiryDate(LocalDateTime.now().minusDays(1));
        given(couponRepository.findByCodeIgnoreCase("SAVE20")).willReturn(Optional.of(percentageCoupon));

        assertThatThrownBy(() -> couponService.validateCoupon("SAVE20", new BigDecimal("200")))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Coupon has expired");
    }
}
