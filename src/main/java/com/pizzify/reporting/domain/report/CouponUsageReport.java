package com.pizzify.reporting.domain.report;

import com.pizzify.reporting.domain.valueobject.Money;

import java.util.List;

public record CouponUsageReport(
    long ordersWithCoupon,
    Money totalDiscount,
    List<CouponUsageLine> byCoupon
) {

    public static CouponUsageReport of(
        final long ordersWithCoupon,
        final Money totalDiscount,
        final List<CouponUsageLine> byCoupon
    ) {
        return new CouponUsageReport(ordersWithCoupon, totalDiscount, List.copyOf(byCoupon));
    }
}
