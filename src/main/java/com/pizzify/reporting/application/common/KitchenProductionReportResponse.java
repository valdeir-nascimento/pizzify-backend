package com.pizzify.reporting.application.common;

import com.pizzify.reporting.domain.report.KitchenProductionReport;
import com.pizzify.reporting.domain.valueobject.Period;

import java.math.BigDecimal;
import java.time.Instant;

public record KitchenProductionReportResponse(
    Instant from,
    Instant to,
    long queued,
    long inProgress,
    long ready,
    long cancelled,
    BigDecimal averageProductionMinutes
) {

    public static KitchenProductionReportResponse from(final Period period, final KitchenProductionReport report) {
        return new KitchenProductionReportResponse(
            period.startsAt(),
            period.endsAt(),
            report.queued(),
            report.inProgress(),
            report.ready(),
            report.cancelled(),
            report.averageProductionMinutes());
    }
}
