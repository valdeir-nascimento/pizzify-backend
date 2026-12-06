package com.pizzify.promotion.application.update;

import com.pizzify.promotion.application.common.CouponResponse;
import com.pizzify.promotion.domain.enums.DiscountType;
import com.pizzify.shared.application.Command;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record UpdateCouponCommand(
    UUID id,
    String description,
    DiscountType discountType,
    BigDecimal discountValue,
    Instant validFrom,
    Instant validUntil,
    BigDecimal minimumOrderTotal,
    Integer usageLimit
) implements Command<CouponResponse> {
}
