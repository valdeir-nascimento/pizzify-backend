package com.pizzify.reporting.domain.valueobject;

import com.pizzify.shared.domain.common.ValueObject;

import java.time.Instant;
import java.util.Objects;

public final class Period extends ValueObject {

    private final Instant startsAt;
    private final Instant endsAt;

    private Period(final Instant startsAt, final Instant endsAt) {
        this.startsAt = startsAt;
        this.endsAt = endsAt;
    }

    public static Period of(final Instant startsAt, final Instant endsAt) {
        return new Period(Objects.requireNonNull(startsAt, "startsAt"), Objects.requireNonNull(endsAt, "endsAt"));
    }

    public Instant startsAt() {
        return startsAt;
    }

    public Instant endsAt() {
        return endsAt;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Period other)) {
            return false;
        }
        return startsAt.equals(other.startsAt) && endsAt.equals(other.endsAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(startsAt, endsAt);
    }
}
