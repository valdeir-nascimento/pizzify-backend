package com.pizzify.promotion.presentation.coupon.request;

import com.pizzify.promotion.application.create.CreateCouponCommand;
import com.pizzify.promotion.domain.enums.DiscountType;

import java.math.BigDecimal;
import java.time.Instant;

public record CreateCouponRequest(
    String code,
    String description,
    DiscountType discountType,
    BigDecimal discountValue,
    Instant validFrom,
    Instant validUntil,
    BigDecimal minimumOrderTotal,
    Integer usageLimit
) {

    public CreateCouponCommand from() {
        return new CreateCouponCommand(
            code,
            description,
            discountType,
            discountValue,
            validFrom,
            validUntil,
            minimumOrderTotal,
            usageLimit
        );
    }
}
