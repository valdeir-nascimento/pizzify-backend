package com.pizzify.identity.domain.aggregate;

import com.pizzify.shared.domain.common.Identifier;

import java.util.Objects;
import java.util.UUID;

public final class AccountId extends Identifier<UUID> {

    private final UUID value;

    private AccountId(final UUID value) {
        this.value = Objects.requireNonNull(value, "value");
    }

    public static AccountId of(final UUID value) {
        return new AccountId(value);
    }

    public static AccountId of(final String value) {
        return new AccountId(UUID.fromString(value));
    }

    public static AccountId newId() {
        return new AccountId(UUID.randomUUID());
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
        final AccountId other = (AccountId) o;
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
