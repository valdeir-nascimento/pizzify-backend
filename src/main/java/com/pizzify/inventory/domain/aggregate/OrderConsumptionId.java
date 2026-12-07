package com.pizzify.inventory.domain.aggregate;

import com.pizzify.shared.domain.common.Identifier;

import java.util.Objects;
import java.util.UUID;

/**
 * Identificador do consumo de pedido (raiz do agregado {@link OrderConsumption}). Espelha {@code RecipeId}.
 */
public final class OrderConsumptionId extends Identifier<UUID> {

    private final UUID value;

    private OrderConsumptionId(final UUID value) {
        this.value = Objects.requireNonNull(value, "value");
    }

    public static OrderConsumptionId of(final UUID value) {
        return new OrderConsumptionId(value);
    }

    public static OrderConsumptionId of(final String value) {
        return new OrderConsumptionId(UUID.fromString(value));
    }

    public static OrderConsumptionId newId() {
        return new OrderConsumptionId(UUID.randomUUID());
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
        final OrderConsumptionId other = (OrderConsumptionId) o;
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
