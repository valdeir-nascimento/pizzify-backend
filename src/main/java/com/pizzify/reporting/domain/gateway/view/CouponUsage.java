package com.pizzify.reporting.domain.gateway.view;

import com.pizzify.reporting.domain.valueobject.Money;

import java.time.Instant;
import java.util.UUID;

public record CouponUsage(
    UUID orderId,
    String couponCode,
    Money discount,
    Instant appliedAt
) {
}
