package com.pizzify.order.domain.aggregate;

import com.pizzify.shared.domain.common.Identifier;

import java.util.Objects;
import java.util.UUID;

public final class OrderId extends Identifier<UUID> {

    private final UUID value;

    private OrderId(final UUID value) {
        this.value = Objects.requireNonNull(value, "value");
    }

    public static OrderId of(final UUID value) {
        return new OrderId(value);
    }

    public static OrderId of(final String value) {
        return new OrderId(UUID.fromString(value));
    }

    public static OrderId newId() {
        return new OrderId(UUID.randomUUID());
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
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final OrderId other = (OrderId) o;
        return value.equals(other.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
