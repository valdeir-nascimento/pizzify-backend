package com.pizzify.reporting.application.common;

import com.pizzify.reporting.domain.report.CouponUsageLine;
import com.pizzify.reporting.domain.report.CouponUsageReport;
import com.pizzify.reporting.domain.valueobject.Period;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record CouponUsageReportResponse(
    Instant from,
    Instant to,
    long ordersWithCoupon,
    BigDecimal totalDiscount,
    List<CouponUsageLineResponse> byCoupon
) {

    public record CouponUsageLineResponse(
        String couponCode,
        long uses,
        BigDecimal totalDiscount
    ) {
    }

    public static CouponUsageReportResponse from(final Period period, final CouponUsageReport report) {
        final List<CouponUsageLineResponse> lines = report.byCoupon().stream()
            .map(CouponUsageReportResponse::toResponse)
            .toList();
        return new CouponUsageReportResponse(
            period.startsAt(),
            period.endsAt(),
            report.ordersWithCoupon(),
            report.totalDiscount().amount(),
            lines);
    }

    private static CouponUsageLineResponse toResponse(final CouponUsageLine line) {
        return new CouponUsageLineResponse(line.couponCode(), line.uses(), line.totalDiscount().amount());
    }
}
