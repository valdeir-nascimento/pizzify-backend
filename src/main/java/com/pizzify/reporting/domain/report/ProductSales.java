package com.pizzify.reporting.domain.report;

import com.pizzify.reporting.domain.valueobject.Money;

import java.util.UUID;

public record ProductSales(
    UUID productId,
    String productName,
    long totalQuantity,
    Money totalRevenue
) {
}
