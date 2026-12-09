package com.pizzify.promotion.domain.aggregate;

import com.pizzify.promotion.domain.valueobject.CouponCode;
import com.pizzify.promotion.domain.valueobject.Discount;
import com.pizzify.promotion.domain.valueobject.Money;
import com.pizzify.promotion.domain.valueobject.ValidityWindow;

import java.time.Instant;

public final class CouponBuilder {

    private CouponId id;
    private CouponCode code;
    private String description;
    private Discount discount;
    private ValidityWindow validityWindow;
    private Money minimumOrderTotal;
    private Integer usageLimit;
    private int usageCount;
    private boolean active;
    private long version;
    private Instant createdAt;
    private Instant updatedAt;

    CouponBuilder() {
    }

    public CouponBuilder id(final CouponId id) {
        this.id = id;
        return this;
    }

    public CouponBuilder code(final CouponCode code) {
        this.code = code;
        return this;
    }

    public CouponBuilder description(final String description) {
        this.description = description;
        return this;
    }

    public CouponBuilder discount(final Discount discount) {
        this.discount = discount;
        return this;
    }

    public CouponBuilder validityWindow(final ValidityWindow validityWindow) {
        this.validityWindow = validityWindow;
        return this;
    }

    public CouponBuilder minimumOrderTotal(final Money minimumOrderTotal) {
        this.minimumOrderTotal = minimumOrderTotal;
        return this;
    }

    public CouponBuilder usageLimit(final Integer usageLimit) {
        this.usageLimit = usageLimit;
        return this;
    }

    public CouponBuilder usageCount(final int usageCount) {
        this.usageCount = usageCount;
        return this;
    }

    public CouponBuilder active(final boolean active) {
        this.active = active;
        return this;
    }

    public CouponBuilder version(final long version) {
        this.version = version;
        return this;
    }

    public CouponBuilder createdAt(final Instant createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    public CouponBuilder updatedAt(final Instant updatedAt) {
        this.updatedAt = updatedAt;
        return this;
    }

    public Coupon build() {
        return new Coupon(
            id,
            code,
            description,
            discount,
            validityWindow,
            minimumOrderTotal,
            usageLimit,
            usageCount,
            active,
            version,
            createdAt,
            updatedAt
        );
    }
}
