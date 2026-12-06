package com.pizzify.promotion.domain.aggregate;

import com.pizzify.shared.domain.common.Identifier;

import java.util.Objects;
import java.util.UUID;

/**
 * Identidade opaca de uma {@link CouponApplication} (UUID).
 */
public final class CouponApplicationId extends Identifier<UUID> {

    private final UUID value;

    private CouponApplicationId(final UUID value) {
        this.value = Objects.requireNonNull(value, "value");
    }

    public static CouponApplicationId of(final UUID value) {
        return new CouponApplicationId(value);
    }

    public static CouponApplicationId of(final String value) {
        return new CouponApplicationId(UUID.fromString(value));
    }

    public static CouponApplicationId newId() {
        return new CouponApplicationId(UUID.randomUUID());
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
        if (!(o instanceof CouponApplicationId other)) {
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
