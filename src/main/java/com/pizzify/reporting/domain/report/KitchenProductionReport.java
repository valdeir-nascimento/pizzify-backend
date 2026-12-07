package com.pizzify.reporting.domain.report;

import java.math.BigDecimal;

public record KitchenProductionReport(
    long queued,
    long inProgress,
    long ready,
    long cancelled,
    BigDecimal averageProductionMinutes
) {

    public static KitchenProductionReport of(
        final long queued,
        final long inProgress,
        final long ready,
        final long cancelled,
        final BigDecimal averageProductionMinutes
    ) {
        return new KitchenProductionReport(
            queued,
            inProgress,
            ready,
            cancelled,
            averageProductionMinutes
        );
    }
}
