package com.pizzify.inventory.domain.aggregate;

import com.pizzify.shared.domain.common.Identifier;

import java.util.Objects;
import java.util.UUID;

public final class RecipeId extends Identifier<UUID> {

    private final UUID value;

    private RecipeId(final UUID value) {
        this.value = Objects.requireNonNull(value, "value");
    }

    public static RecipeId of(final UUID value) {
        return new RecipeId(value);
    }

    public static RecipeId of(final String value) {
        return new RecipeId(UUID.fromString(value));
    }

    public static RecipeId newId() {
        return new RecipeId(UUID.randomUUID());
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
        final RecipeId other = (RecipeId) o;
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
