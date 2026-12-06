package com.pizzify.reporting.application.sales;

import com.pizzify.reporting.application.common.SalesReportResponse;
import com.pizzify.shared.application.Query;

import java.time.Instant;

public record GetSalesReportQuery(Instant from, Instant to) implements Query<SalesReportResponse> {
}
