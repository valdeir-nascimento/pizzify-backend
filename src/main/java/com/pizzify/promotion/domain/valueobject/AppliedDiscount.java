package com.pizzify.promotion.domain.valueobject;

/**
 * Resultado do cálculo de {@code Coupon.applyTo}: o valor do desconto e o total final (≥ 0). É um
 * valor transitório — a persistência do fato fica no agregado {@code CouponApplication}.
 */
public record AppliedDiscount(Money discountAmount, Money finalTotal) {
}
