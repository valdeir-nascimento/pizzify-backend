package com.pizzify.promotion.application.common;

import com.pizzify.promotion.domain.aggregate.Coupon;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Projeção de leitura de um {@link Coupon} para a apresentação (contrato {@code CouponResponse}).
 */
public record CouponResponse(
    UUID id,
    String code,
    String description,
    String discountType,
    BigDecimal discountValue,
    Instant validFrom,
    Instant validUntil,
    BigDecimal minimumOrderTotal,
    Integer usageLimit,
    int usageCount,
    boolean active,
    Instant createdAt,
    Instant updatedAt
) {

    public static CouponResponse from(final Coupon coupon) {
        return new CouponResponse(
            coupon.getId().getValue(),
            coupon.getCode().value(),
            coupon.getDescription(),
            coupon.getDiscount().type().name(),
            coupon.getDiscount().value(),
            coupon.getValidityWindow().startsAt(),
            coupon.getValidityWindow().endsAt(),
            coupon.getMinimumOrderTotal() == null ? null : coupon.getMinimumOrderTotal().amount(),
            coupon.getUsageLimit(),
            coupon.getUsageCount(),
            coupon.isActive(),
            coupon.getCreatedAt(),
            coupon.getUpdatedAt());
    }
}
