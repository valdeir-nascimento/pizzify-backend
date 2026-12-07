package com.pizzify.reporting.application.production;

import com.pizzify.reporting.application.common.KitchenProductionReportResponse;
import com.pizzify.shared.application.Query;

import java.time.Instant;

public record GetKitchenProductionReportQuery(Instant from, Instant to)
    implements Query<KitchenProductionReportResponse> {
}
