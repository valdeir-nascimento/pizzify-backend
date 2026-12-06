package com.pizzify.promotion.presentation.coupon.request;

import com.pizzify.promotion.application.update.UpdateCouponCommand;
import com.pizzify.promotion.domain.enums.DiscountType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record UpdateCouponRequest(
    String description,
    DiscountType discountType,
    BigDecimal discountValue,
    Instant validFrom,
    Instant validUntil,
    BigDecimal minimumOrderTotal,
    Integer usageLimit
) {

    public UpdateCouponCommand from(final UUID id) {
        return new UpdateCouponCommand(
            id,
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
