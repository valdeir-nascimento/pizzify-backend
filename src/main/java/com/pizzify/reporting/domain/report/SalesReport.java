package com.pizzify.reporting.domain.report;

import com.pizzify.reporting.domain.valueobject.Money;

public record SalesReport(
    Money grossRevenue,
    Money totalDiscount,
    Money netRevenue,
    long orderCount,
    Money averageTicket
) {

    public static SalesReport of(
        final Money grossRevenue,
        final Money totalDiscount,
        final Money netRevenue,
        final long orderCount,
        final Money averageTicket
    ) {
        return new SalesReport(
            grossRevenue,
            totalDiscount,
            netRevenue,
            orderCount,
            averageTicket
        );
    }
}
