package com.pizzify.reporting.domain.report;

import com.pizzify.reporting.domain.valueobject.Money;

public record CouponUsageLine(
    String couponCode,
    long uses,
    Money totalDiscount
) {
}
