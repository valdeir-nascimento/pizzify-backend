package com.pizzify.reporting.domain;

import com.pizzify.reporting.domain.valueobject.Period;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Period (reporting)")
class PeriodTest {

    private static final Instant FROM = Instant.parse("2026-12-01T00:00:00Z");
    private static final Instant TO = Instant.parse("2026-12-31T23:59:59Z");

    @Test
    @DisplayName("Keeps the given bounds")
    void givenBounds_whenOf_thenExposesThem() {
        final Period period = Period.of(FROM, TO);

        assertThat(period.startsAt()).isEqualTo(FROM);
        assertThat(period.endsAt()).isEqualTo(TO);
    }

    @Test
    @DisplayName("Rejects null bounds (the use case validates business rules before building)")
    void givenNullBound_whenOf_thenThrows() {
        assertThatThrownBy(() -> Period.of(null, TO)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> Period.of(FROM, null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("Two periods with the same bounds are equal")
    void givenSameBounds_whenEquals_thenEqual() {
        assertThat(Period.of(FROM, TO)).isEqualTo(Period.of(FROM, TO)).hasSameHashCodeAs(Period.of(FROM, TO));
    }
}
