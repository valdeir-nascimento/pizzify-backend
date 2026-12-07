package com.pizzify.order.domain.aggregate;

import com.pizzify.shared.domain.common.Identifier;

import java.util.Objects;
import java.util.UUID;

public final class OrderItemId extends Identifier<UUID> {

    private final UUID value;

    private OrderItemId(final UUID value) {
        this.value = Objects.requireNonNull(value, "value");
    }

    public static OrderItemId of(final UUID value) {
        return new OrderItemId(value);
    }

    public static OrderItemId of(final String value) {
        return new OrderItemId(UUID.fromString(value));
    }

    public static OrderItemId newId() {
        return new OrderItemId(UUID.randomUUID());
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
        final OrderItemId other = (OrderItemId) o;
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
