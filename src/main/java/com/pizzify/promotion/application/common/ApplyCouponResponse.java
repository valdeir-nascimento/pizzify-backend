package com.pizzify.promotion.application.common;

import com.pizzify.promotion.domain.aggregate.CouponApplication;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ApplyCouponResponse(
    UUID applicationId,
    String couponCode,
    UUID orderId,
    BigDecimal orderTotal,
    BigDecimal discountAmount,
    BigDecimal finalTotal,
    Instant appliedAt
) {

    public static ApplyCouponResponse from(final CouponApplication application, final String couponCode) {
        return new ApplyCouponResponse(
            application.getId().getValue(),
            couponCode,
            application.getOrderId(),
            application.getOrderTotal().amount(),
            application.getDiscountAmount().amount(),
            application.getFinalTotal().amount(),
            application.getAppliedAt());
    }
}
