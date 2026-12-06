package com.pizzify.reporting.domain;

import com.pizzify.reporting.domain.report.KitchenProductionReport;
import com.pizzify.reporting.domain.service.KitchenProductionCalculator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.pizzify.reporting.support.ReportingTestData.aKitchenTicket;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("KitchenProductionCalculator")
class KitchenProductionCalculatorTest {

    private final KitchenProductionCalculator calculator = new KitchenProductionCalculator();

    @Test
    @DisplayName("Counts tickets by status")
    void givenTickets_whenCalculating_thenCountsPerStatus() {
        final KitchenProductionReport report = calculator.calculate(List.of(
            aKitchenTicket().queued().build(),
            aKitchenTicket().inProgress().build(),
            aKitchenTicket().readyAfter(10).build(),
            aKitchenTicket().cancelled().build()));

        assertThat(report.queued()).isEqualTo(1);
        assertThat(report.inProgress()).isEqualTo(1);
        assertThat(report.ready()).isEqualTo(1);
        assertThat(report.cancelled()).isEqualTo(1);
    }

    @Test
    @DisplayName("Average production time considers only ready tickets (opened to ready, in minutes)")
    void givenReadyTickets_whenCalculating_thenAverageMinutesOverReadyOnly() {
        final KitchenProductionReport report = calculator.calculate(List.of(
            aKitchenTicket().readyAfter(10).build(),
            aKitchenTicket().readyAfter(20).build(),
            aKitchenTicket().queued().build(),
            aKitchenTicket().inProgress().build()));

        assertThat(report.ready()).isEqualTo(2);
        assertThat(report.averageProductionMinutes()).isEqualByComparingTo("15.00");
    }

    @Test
    @DisplayName("Average production time is null when there are no ready tickets")
    void givenNoReadyTickets_whenCalculating_thenAverageIsNull() {
        final KitchenProductionReport report = calculator.calculate(List.of(
            aKitchenTicket().queued().build(),
            aKitchenTicket().cancelled().build()));

        assertThat(report.ready()).isZero();
        assertThat(report.averageProductionMinutes()).isNull();
    }

    @Test
    @DisplayName("Empty period yields zeroed counts and a null average")
    void givenNoTickets_whenCalculating_thenZerosAndNullAverage() {
        final KitchenProductionReport report = calculator.calculate(List.of());

        assertThat(report.queued()).isZero();
        assertThat(report.inProgress()).isZero();
        assertThat(report.ready()).isZero();
        assertThat(report.cancelled()).isZero();
        assertThat(report.averageProductionMinutes()).isNull();
    }
}
