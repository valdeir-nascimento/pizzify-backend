package com.pizzify.promotion.support;

import com.pizzify.promotion.application.common.CouponResponse;
import com.pizzify.promotion.domain.aggregate.Coupon;
import com.pizzify.promotion.domain.aggregate.CouponId;
import com.pizzify.promotion.domain.valueobject.CouponCode;
import com.pizzify.promotion.domain.valueobject.Discount;
import com.pizzify.promotion.domain.valueobject.Money;
import com.pizzify.promotion.domain.valueobject.ValidityWindow;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Test Data Builder do agregado {@link Coupon}: monta um cupom já existente (reconstituído) com
 * valores padrão válidos (percentual de 10%, vigente agora, sem mínimo/limite, ativo), sobrescritos
 * de forma fluente só onde o teste se importa.
 */
public final class CouponTestDataBuilder {

    private CouponId id = CouponId.newId();
    private CouponCode code = CouponCode.of("PIZZA10");
    private String description = "Dez por cento de desconto";
    private Discount discount = Discount.percentage(new BigDecimal("10"));
    private ValidityWindow validityWindow = ValidityWindow.of(
        Instant.now().minus(1, ChronoUnit.DAYS), Instant.now().plus(30, ChronoUnit.DAYS));
    private Money minimumOrderTotal = null;
    private Integer usageLimit = null;
    private int usageCount = 0;
    private boolean active = true;
    private long version = 0L;
    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    private CouponTestDataBuilder() {
    }

    public static CouponTestDataBuilder aCoupon() {
        return new CouponTestDataBuilder();
    }

    public CouponTestDataBuilder withId(final CouponId id) {
        this.id = id;
        return this;
    }

    public CouponTestDataBuilder withCode(final String code) {
        this.code = CouponCode.of(code);
        return this;
    }

    public CouponTestDataBuilder withDescription(final String description) {
        this.description = description;
        return this;
    }

    public CouponTestDataBuilder withDiscount(final Discount discount) {
        this.discount = discount;
        return this;
    }

    public CouponTestDataBuilder withPercentage(final String percent) {
        this.discount = Discount.percentage(new BigDecimal(percent));
        return this;
    }

    public CouponTestDataBuilder withFixed(final String amount) {
        this.discount = Discount.fixed(new BigDecimal(amount));
        return this;
    }

    public CouponTestDataBuilder withValidityWindow(final ValidityWindow validityWindow) {
        this.validityWindow = validityWindow;
        return this;
    }

    public CouponTestDataBuilder withWindow(final Instant startsAt, final Instant endsAt) {
        this.validityWindow = ValidityWindow.of(startsAt, endsAt);
        return this;
    }

    public CouponTestDataBuilder withMinimumOrderTotal(final String amount) {
        this.minimumOrderTotal = Money.of(new BigDecimal(amount));
        return this;
    }

    public CouponTestDataBuilder withUsageLimit(final Integer usageLimit) {
        this.usageLimit = usageLimit;
        return this;
    }

    public CouponTestDataBuilder withUsageCount(final int usageCount) {
        this.usageCount = usageCount;
        return this;
    }

    public CouponTestDataBuilder active() {
        this.active = true;
        return this;
    }

    public CouponTestDataBuilder inactive() {
        this.active = false;
        return this;
    }

    public Coupon build() {
        return Coupon.builder()
            .id(id)
            .code(code)
            .description(description)
            .discount(discount)
            .validityWindow(validityWindow)
            .minimumOrderTotal(minimumOrderTotal)
            .usageLimit(usageLimit)
            .usageCount(usageCount)
            .active(active)
            .version(version)
            .createdAt(createdAt)
            .updatedAt(updatedAt)
            .build();
    }

    public CouponResponse buildResponse() {
        return CouponResponse.from(build());
    }
}
