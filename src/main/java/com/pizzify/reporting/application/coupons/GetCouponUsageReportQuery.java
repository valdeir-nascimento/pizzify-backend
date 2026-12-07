package com.pizzify.reporting.application.coupons;

import com.pizzify.reporting.application.common.CouponUsageReportResponse;
import com.pizzify.shared.application.Query;

import java.time.Instant;

public record GetCouponUsageReportQuery(Instant from, Instant to) implements Query<CouponUsageReportResponse> {
}
