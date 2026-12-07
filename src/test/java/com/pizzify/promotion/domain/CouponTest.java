package com.pizzify.promotion.domain;

import com.pizzify.promotion.domain.aggregate.Coupon;
import com.pizzify.promotion.domain.enums.DiscountType;
import com.pizzify.promotion.domain.enums.PromotionErrorCodes;
import com.pizzify.promotion.domain.valueobject.AppliedDiscount;
import com.pizzify.promotion.domain.valueobject.Money;
import com.pizzify.shared.domain.ErrorCode;
import com.pizzify.shared.domain.exception.DomainException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static com.pizzify.promotion.support.CouponTestDataBuilder.aCoupon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

@DisplayName("Coupon aggregate")
class CouponTest {

    private final Instant from = Instant.now().minus(1, ChronoUnit.DAYS);
    private final Instant until = Instant.now().plus(30, ChronoUnit.DAYS);

    @Test
    @DisplayName("create: born active with usage 0 and a normalized code")
    void givenValidData_whenCreating_thenActiveZeroUsageNormalized() {
        Coupon coupon = Coupon.create("pizza10 ", "Dez por cento", DiscountType.PERCENTAGE,
            new BigDecimal("10"), from, until, new BigDecimal("50.00"), 100);

        assertThat(coupon.getCode().value()).isEqualTo("PIZZA10");
        assertThat(coupon.isActive()).isTrue();
        assertThat(coupon.getUsageCount()).isZero();
        assertThat(coupon.getMinimumOrderTotal().amount()).isEqualByComparingTo("50.00");
        assertThat(coupon.getUsageLimit()).isEqualTo(100);
    }

    @Test
    @DisplayName("create: accumulates every field violation at once")
    void givenMultipleInvalidFields_whenCreating_thenAccumulate() {
        DomainException ex = catchThrowableOfType(
            () -> Coupon.create(" ", null, DiscountType.PERCENTAGE, new BigDecimal("150"),
                until, from, new BigDecimal("0.00"), 0),
            DomainException.class);

        List<ErrorCode> codes = ex.getErrors().stream().map(e -> e.code()).toList();
        assertThat(codes).contains(
            PromotionErrorCodes.CODE_REQUIRED,
            PromotionErrorCodes.DISCOUNT_INVALID,
            PromotionErrorCodes.VALIDITY_WINDOW_INVALID,
            PromotionErrorCodes.MINIMUM_ORDER_INVALID,
            PromotionErrorCodes.USAGE_LIMIT_INVALID);
    }

    @Test
    @DisplayName("update: changes editable fields but keeps code and active")
    void givenCoupon_whenUpdating_thenCodeAndActiveUnchanged() {
        Coupon coupon = aCoupon().withCode("PIZZA10").active().build();

        coupon.update("Nova descrição", DiscountType.FIXED_AMOUNT, new BigDecimal("15.00"),
            from, until, null, 5);

        assertThat(coupon.getCode().value()).isEqualTo("PIZZA10");
        assertThat(coupon.isActive()).isTrue();
        assertThat(coupon.getDiscount().type()).isEqualTo(DiscountType.FIXED_AMOUNT);
        assertThat(coupon.getUsageLimit()).isEqualTo(5);
    }

    @Test
    @DisplayName("deactivate: turns inactive, then refuses a second deactivation")
    void givenActiveCoupon_whenDeactivating_thenInactiveAndRefuseAgain() {
        Coupon coupon = aCoupon().active().build();

        coupon.deactivate();
        assertThat(coupon.isActive()).isFalse();

        DomainException ex = catchThrowableOfType(coupon::deactivate, DomainException.class);
        assertThat(ex.getErrors().getFirst().code()).isEqualTo(PromotionErrorCodes.COUPON_ALREADY_INACTIVE);
    }

    @Test
    @DisplayName("applyTo: eligible coupon returns discount/final and increments usage")
    void givenEligible_whenApplyTo_thenComputeAndIncrement() {
        Coupon coupon = aCoupon().withPercentage("10").withUsageLimit(100).withUsageCount(0).build();

        AppliedDiscount applied = coupon.applyTo(Money.of(new BigDecimal("80.00")), Instant.now());

        assertThat(applied.discountAmount().amount()).isEqualByComparingTo("8.00");
        assertThat(applied.finalTotal().amount()).isEqualByComparingTo("72.00");
        assertThat(coupon.getUsageCount()).isEqualTo(1);
    }

    @Test
    @DisplayName("applyTo: a fixed discount larger than the total yields a zero final total")
    void givenFixedOverTotal_whenApplyTo_thenFinalZero() {
        Coupon coupon = aCoupon().withFixed("50.00").build();

        AppliedDiscount applied = coupon.applyTo(Money.of(new BigDecimal("30.00")), Instant.now());

        assertThat(applied.discountAmount().amount()).isEqualByComparingTo("30.00");
        assertThat(applied.finalTotal().amount()).isEqualByComparingTo("0.00");
    }

    @Test
    @DisplayName("applyTo: accumulates every eligibility refusal and does not increment usage")
    void givenIneligible_whenApplyTo_thenAccumulateRefusals() {
        Instant pastStart = Instant.parse("2020-01-01T00:00:00Z");
        Instant pastEnd = Instant.parse("2020-02-01T00:00:00Z");
        Coupon coupon = aCoupon()
            .inactive()
            .withWindow(pastStart, pastEnd)
            .withUsageLimit(1)
            .withUsageCount(1)
            .withMinimumOrderTotal("100.00")
            .build();

        DomainException ex = catchThrowableOfType(
            () -> coupon.applyTo(Money.of(new BigDecimal("80.00")), Instant.now()),
            DomainException.class);

        List<ErrorCode> codes = ex.getErrors().stream().map(e -> e.code()).toList();
        assertThat(codes).contains(
            PromotionErrorCodes.COUPON_INACTIVE,
            PromotionErrorCodes.COUPON_NOT_IN_VALIDITY_WINDOW,
            PromotionErrorCodes.COUPON_USAGE_LIMIT_REACHED,
            PromotionErrorCodes.COUPON_BELOW_MINIMUM_ORDER);
        assertThat(coupon.getUsageCount()).isEqualTo(1);
    }
}
