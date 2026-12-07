package com.pizzify.inventory.domain.aggregate;

import com.pizzify.shared.domain.common.Identifier;

import java.util.Objects;
import java.util.UUID;

public final class StockMovementId extends Identifier<UUID> {

    private final UUID value;

    private StockMovementId(final UUID value) {
        this.value = Objects.requireNonNull(value, "value");
    }

    public static StockMovementId of(final UUID value) {
        return new StockMovementId(value);
    }

    public static StockMovementId newId() {
        return new StockMovementId(UUID.randomUUID());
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
        final StockMovementId other = (StockMovementId) o;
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
