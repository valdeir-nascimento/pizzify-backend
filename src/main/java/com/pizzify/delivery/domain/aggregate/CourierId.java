package com.pizzify.delivery.domain.aggregate;

import com.pizzify.shared.domain.common.Identifier;

import java.util.Objects;
import java.util.UUID;

public final class CourierId extends Identifier<UUID> {

    private final UUID value;

    private CourierId(final UUID value) {
        this.value = Objects.requireNonNull(value, "value");
    }

    public static CourierId of(final UUID value) {
        return new CourierId(value);
    }

    public static CourierId of(final String value) {
        return new CourierId(UUID.fromString(value));
    }

    public static CourierId newId() {
        return new CourierId(UUID.randomUUID());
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
        final CourierId other = (CourierId) o;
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
