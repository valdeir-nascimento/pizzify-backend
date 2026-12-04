package com.pizzify.product.domain.aggregate;

import com.pizzify.shared.domain.common.Identifier;

import java.util.Objects;
import java.util.UUID;

public final class CategoryId extends Identifier<UUID> {

    private final UUID value;

    private CategoryId(final UUID value) {
        this.value = Objects.requireNonNull(value, "value");
    }

    public static CategoryId of(final UUID value) {
        return new CategoryId(value);
    }

    public static CategoryId of(final String value) {
        return new CategoryId(UUID.fromString(value));
    }

    public static CategoryId newId() {
        return new CategoryId(UUID.randomUUID());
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
        final CategoryId other = (CategoryId) o;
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
