package com.pizzify.inventory.domain.aggregate;

import com.pizzify.shared.domain.common.Identifier;

import java.util.Objects;
import java.util.UUID;

public final class StockItemId extends Identifier<UUID> {

    private final UUID value;

    private StockItemId(final UUID value) {
        this.value = Objects.requireNonNull(value, "value");
    }

    public static StockItemId of(final UUID value) {
        return new StockItemId(value);
    }

    public static StockItemId of(final String value) {
        return new StockItemId(UUID.fromString(value));
    }

    public static StockItemId newId() {
        return new StockItemId(UUID.randomUUID());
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
        final StockItemId other = (StockItemId) o;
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
