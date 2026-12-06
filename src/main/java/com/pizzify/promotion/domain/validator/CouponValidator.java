package com.pizzify.promotion.domain.validator;

import com.pizzify.promotion.domain.aggregate.Coupon;
import com.pizzify.promotion.domain.enums.PromotionErrorCodes;
import com.pizzify.shared.domain.validation.ValidationHandler;
import com.pizzify.shared.domain.validation.Validator;

/**
 * Regras de invariância do {@link Coupon} que não são enforçadas na construção dos próprios Value
 * Objects: o valor mínimo de pedido (quando presente) deve ser positivo e o limite de uso (quando
 * presente) deve ser ≥ 1. Código, desconto e janela já recusam na fábrica dos respectivos VOs e,
 * quando falham, a violação já está acumulada no {@code Notification} — por isso não são rechecados
 * aqui (evita erro duplicado).
 */
public class CouponValidator extends Validator {

    private final Coupon coupon;

    public CouponValidator(final Coupon coupon, final ValidationHandler handler) {
        super(handler);
        this.coupon = coupon;
    }

    @Override
    public void validate() {
        validateMinimumOrderTotal();
        validateUsageLimit();
    }

    private void validateMinimumOrderTotal() {
        addErrorIf(
            coupon.getMinimumOrderTotal() != null && !coupon.getMinimumOrderTotal().isPositive(),
            PromotionErrorCodes.MINIMUM_ORDER_INVALID,
            "Valor mínimo do pedido deve ser maior que zero.",
            "minimumOrderTotal");
    }

    private void validateUsageLimit() {
        addErrorIf(
            coupon.getUsageLimit() != null && coupon.getUsageLimit() < 1,
            PromotionErrorCodes.USAGE_LIMIT_INVALID,
            "Limite de uso deve ser maior ou igual a 1.",
            "usageLimit");
    }
}
