package com.pizzify.promotion.domain.aggregate;

import com.pizzify.shared.domain.common.Identifier;

import java.util.Objects;
import java.util.UUID;

/**
 * Identidade opaca de um {@link Coupon} (UUID), espelhando {@code OrderId}.
 */
public final class CouponId extends Identifier<UUID> {

    private final UUID value;

    private CouponId(final UUID value) {
        this.value = Objects.requireNonNull(value, "value");
    }

    public static CouponId of(final UUID value) {
        return new CouponId(value);
    }

    public static CouponId of(final String value) {
        return new CouponId(UUID.fromString(value));
    }

    public static CouponId newId() {
        return new CouponId(UUID.randomUUID());
    }

    @Override
    public UUID getValue() {
        return value;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CouponId other)) {
            return false;
        }
        return value.equals(other.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
