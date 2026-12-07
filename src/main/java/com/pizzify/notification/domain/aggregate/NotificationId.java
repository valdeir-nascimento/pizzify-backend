package com.pizzify.notification.domain.aggregate;

import com.pizzify.shared.domain.common.Identifier;

import java.util.Objects;
import java.util.UUID;

/**
 * Identificador do agregado {@link Notification}. Espelha {@code PaymentId}/{@code OrderId}.
 */
public final class NotificationId extends Identifier<UUID> {

    private final UUID value;

    private NotificationId(final UUID value) {
        this.value = Objects.requireNonNull(value, "value");
    }

    public static NotificationId of(final UUID value) {
        return new NotificationId(value);
    }

    public static NotificationId of(final String value) {
        return new NotificationId(UUID.fromString(value));
    }

    public static NotificationId newId() {
        return new NotificationId(UUID.randomUUID());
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
        final NotificationId other = (NotificationId) o;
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
