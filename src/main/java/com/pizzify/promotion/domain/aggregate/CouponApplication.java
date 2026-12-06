package com.pizzify.promotion.domain.aggregate;

import com.pizzify.promotion.domain.valueobject.Money;
import com.pizzify.shared.domain.common.AggregateRoot;
import com.pizzify.shared.domain.validation.ValidationHandler;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class CouponApplication extends AggregateRoot<CouponApplicationId> {

    private final CouponId couponId;
    private final UUID orderId;
    private final Money orderTotal;
    private final Money discountAmount;
    private final Money finalTotal;
    private final Instant appliedAt;

    private CouponApplication(
        final CouponApplicationId id,
        final CouponId couponId,
        final UUID orderId,
        final Money orderTotal,
        final Money discountAmount,
        final Money finalTotal,
        final Instant appliedAt
    ) {
        super(id);
        this.couponId = couponId;
        this.orderId = orderId;
        this.orderTotal = orderTotal;
        this.discountAmount = discountAmount;
        this.finalTotal = finalTotal;
        this.appliedAt = appliedAt;
    }

    /**
     * Registra uma aplicação consistente: {@code finalTotal} deve ser igual a
     * {@code orderTotal − discountAmount} (todos os valores são {@link Money}, logo ≥ 0).
     *
     * @throws IllegalArgumentException quando os valores não são consistentes.
     */
    public static CouponApplication record(
        final CouponId couponId,
        final UUID orderId,
        final Money orderTotal,
        final Money discountAmount,
        final Money finalTotal,
        final Instant appliedAt
    ) {
        if (!finalTotal.equals(orderTotal.subtract(discountAmount))) {
            throw new IllegalArgumentException("finalTotal deve ser orderTotal − discountAmount");
        }
        return new CouponApplication(
            CouponApplicationId.newId(),
            couponId,
            orderId,
            orderTotal,
            discountAmount,
            finalTotal,
            appliedAt
        );
    }

    public static CouponApplication reconstitute(
        final CouponApplicationId id,
        final CouponId couponId,
        final UUID orderId,
        final Money orderTotal,
        final Money discountAmount,
        final Money finalTotal,
        final Instant appliedAt
    ) {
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

    @Override
    public void validate(final ValidationHandler handler) {
        // Invariante garantida na fábrica record(...); a aplicação é imutável, sem validação adicional.
    }

    public CouponId getCouponId() {
        return couponId;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public Money getOrderTotal() {
        return orderTotal;
    }

    public Money getDiscountAmount() {
        return discountAmount;
    }

    public Money getFinalTotal() {
        return finalTotal;
    }

    public Instant getAppliedAt() {
        return appliedAt;
    }

    @Override
    public boolean equals(final Object o) {
        return super.equals(o);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }
}
