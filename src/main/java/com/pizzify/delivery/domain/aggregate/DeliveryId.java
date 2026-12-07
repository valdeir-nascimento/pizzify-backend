package com.pizzify.delivery.domain.aggregate;

import com.pizzify.shared.domain.common.Identifier;

import java.util.Objects;
import java.util.UUID;

public final class DeliveryId extends Identifier<UUID> {

    private final UUID value;

    private DeliveryId(final UUID value) {
        this.value = Objects.requireNonNull(value, "value");
    }

    public static DeliveryId of(final UUID value) {
        return new DeliveryId(value);
    }

    public static DeliveryId of(final String value) {
        return new DeliveryId(UUID.fromString(value));
    }

    public static DeliveryId newId() {
        return new DeliveryId(UUID.randomUUID());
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
        final DeliveryId other = (DeliveryId) o;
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
