package com.pizzify.kitchen.domain.aggregate;

import com.pizzify.shared.domain.common.Identifier;

import java.util.Objects;
import java.util.UUID;

public final class KitchenTicketId extends Identifier<UUID> {

    private final UUID value;

    private KitchenTicketId(final UUID value) {
        this.value = Objects.requireNonNull(value, "value");
    }

    public static KitchenTicketId of(final UUID value) {
        return new KitchenTicketId(value);
    }

    public static KitchenTicketId of(final String value) {
        return new KitchenTicketId(UUID.fromString(value));
    }

    public static KitchenTicketId newId() {
        return new KitchenTicketId(UUID.randomUUID());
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
        final KitchenTicketId other = (KitchenTicketId) o;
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
