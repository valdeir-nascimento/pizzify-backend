package com.pizzify.reporting.application.common;

import com.pizzify.reporting.domain.report.SalesReport;
import com.pizzify.reporting.domain.valueobject.Period;

import java.math.BigDecimal;
import java.time.Instant;

public record SalesReportResponse(
    Instant from,
    Instant to,
    BigDecimal grossRevenue,
    BigDecimal totalDiscount,
    BigDecimal netRevenue,
    long orderCount,
    BigDecimal averageTicket
) {

    public static SalesReportResponse from(final Period period, final SalesReport report) {
        return new SalesReportResponse(
            period.startsAt(),
            period.endsAt(),
            report.grossRevenue().amount(),
            report.totalDiscount().amount(),
            report.netRevenue().amount(),
            report.orderCount(),
            report.averageTicket().amount()
        );
    }
}
