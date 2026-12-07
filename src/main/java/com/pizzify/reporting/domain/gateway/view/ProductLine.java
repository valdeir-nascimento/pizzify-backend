package com.pizzify.reporting.domain.gateway.view;

import com.pizzify.reporting.domain.valueobject.Money;

import java.util.UUID;

public record ProductLine(
    UUID productId,
    String productName,
    int quantity,
    Money revenue
) {
}
