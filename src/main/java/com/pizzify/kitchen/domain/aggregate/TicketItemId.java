package com.pizzify.kitchen.domain.aggregate;

import com.pizzify.shared.domain.common.Identifier;

import java.util.Objects;
import java.util.UUID;

public final class TicketItemId extends Identifier<UUID> {

    private final UUID value;

    private TicketItemId(final UUID value) {
        this.value = Objects.requireNonNull(value, "value");
    }

    public static TicketItemId of(final UUID value) {
        return new TicketItemId(value);
    }

    public static TicketItemId of(final String value) {
        return new TicketItemId(UUID.fromString(value));
    }

    public static TicketItemId newId() {
        return new TicketItemId(UUID.randomUUID());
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
        final TicketItemId other = (TicketItemId) o;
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
