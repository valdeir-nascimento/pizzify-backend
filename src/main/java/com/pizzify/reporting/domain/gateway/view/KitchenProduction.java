package com.pizzify.reporting.domain.gateway.view;

import java.time.Instant;

public record KitchenProduction(
    String status,
    Instant openedAt,
    Instant readyAt
) {
}
