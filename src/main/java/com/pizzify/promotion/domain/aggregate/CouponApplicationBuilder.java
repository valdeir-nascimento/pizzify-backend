package com.pizzify.promotion.domain.aggregate;

import com.pizzify.promotion.domain.valueobject.Money;

import java.time.Instant;
import java.util.UUID;

public final class CouponApplicationBuilder {

    private CouponApplicationId id;
    private CouponId couponId;
    private UUID orderId;
    private Money orderTotal;
    private Money discountAmount;
    private Money finalTotal;
    private Instant appliedAt;

    CouponApplicationBuilder() {
    }

    public CouponApplicationBuilder id(final CouponApplicationId id) {
        this.id = id;
        return this;
    }

    public CouponApplicationBuilder couponId(final CouponId couponId) {
        this.couponId = couponId;
        return this;
    }

    public CouponApplicationBuilder orderId(final UUID orderId) {
        this.orderId = orderId;
        return this;
    }

    public CouponApplicationBuilder orderTotal(final Money orderTotal) {
        this.orderTotal = orderTotal;
        return this;
    }

    public CouponApplicationBuilder discountAmount(final Money discountAmount) {
        this.discountAmount = discountAmount;
        return this;
    }

    public CouponApplicationBuilder finalTotal(final Money finalTotal) {
        this.finalTotal = finalTotal;
        return this;
    }

    public CouponApplicationBuilder appliedAt(final Instant appliedAt) {
        this.appliedAt = appliedAt;
        return this;
    }

    public CouponApplication build() {
        return new CouponApplication(
            id,
            couponId,
            orderId,
            orderTotal,
            discountAmount,
            finalTotal,
            appliedAt
        );
    }
}
