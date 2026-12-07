package com.pizzify.reporting.domain.gateway.view;

import com.pizzify.reporting.domain.valueobject.Money;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderSales(
    UUID orderId,
    Money total,
    String status,
    Instant createdAt,
    List<ProductLine> items
) {
}
