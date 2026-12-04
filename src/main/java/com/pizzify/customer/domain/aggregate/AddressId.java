package com.pizzify.customer.domain.aggregate;

import com.pizzify.shared.domain.common.Identifier;

import java.util.Objects;
import java.util.UUID;

public final class AddressId extends Identifier<UUID> {

    private final UUID value;

    private AddressId(final UUID value) {
        this.value = Objects.requireNonNull(value, "value");
    }

    public static AddressId of(final UUID value) {
        return new AddressId(value);
    }

    public static AddressId of(final String value) {
        return new AddressId(UUID.fromString(value));
    }

    public static AddressId newId() {
        return new AddressId(UUID.randomUUID());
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
        final AddressId other = (AddressId) o;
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
