package com.pizzify.promotion.application.common;

import com.pizzify.promotion.domain.aggregate.CouponApplication;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Resultado de uma aplicação de cupom a um pedido (contrato {@code ApplyCouponResponse}). O
 * {@code couponCode} vem do cupom aplicado; os valores são o snapshot registrado.
 */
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
