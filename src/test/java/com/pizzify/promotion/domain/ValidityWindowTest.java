package com.pizzify.promotion.domain;

import com.pizzify.promotion.domain.enums.CouponValidity;
import com.pizzify.promotion.domain.valueobject.ValidityWindow;
import com.pizzify.shared.domain.exception.DomainException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("ValidityWindow value object")
class ValidityWindowTest {

    private final Instant start = Instant.parse("2026-01-01T00:00:00Z");
    private final Instant end = Instant.parse("2026-02-01T00:00:00Z");

    @Test
    @DisplayName("of requires endsAt strictly after startsAt")
    void givenInvertedOrEqual_whenCreating_thenThrow() {
        assertThatThrownBy(() -> ValidityWindow.of(end, start)).isInstanceOf(DomainException.class);
        assertThatThrownBy(() -> ValidityWindow.of(start, start)).isInstanceOf(DomainException.class);
        assertThatThrownBy(() -> ValidityWindow.of(null, end)).isInstanceOf(DomainException.class);
    }

    @Test
    @DisplayName("contains is inclusive on both edges")
    void givenInstants_whenContains_thenInclusiveEdges() {
        ValidityWindow window = ValidityWindow.of(start, end);

        assertThat(window.contains(start)).isTrue();
        assertThat(window.contains(end)).isTrue();
        assertThat(window.contains(start.plus(1, ChronoUnit.DAYS))).isTrue();
        assertThat(window.contains(start.minus(1, ChronoUnit.SECONDS))).isFalse();
        assertThat(window.contains(end.plus(1, ChronoUnit.SECONDS))).isFalse();
    }

    @Test
    @DisplayName("validityAt derives FUTURE / CURRENT / EXPIRED")
    void givenNow_whenValidityAt_thenDerive() {
        ValidityWindow window = ValidityWindow.of(start, end);

        assertThat(window.validityAt(start.minus(1, ChronoUnit.DAYS))).isEqualTo(CouponValidity.FUTURE);
        assertThat(window.validityAt(start.plus(1, ChronoUnit.DAYS))).isEqualTo(CouponValidity.CURRENT);
        assertThat(window.validityAt(end.plus(1, ChronoUnit.DAYS))).isEqualTo(CouponValidity.EXPIRED);
    }
}
