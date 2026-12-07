package com.pizzify.inventory.application.common;

import com.pizzify.inventory.domain.aggregate.ConsumptionLine;
import com.pizzify.inventory.domain.aggregate.OrderConsumption;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderConsumptionResponse(UUID id, UUID orderId, Instant consumedAt, List<Line> lines) {

    public record Line(UUID productId, UUID stockItemId, BigDecimal quantity, boolean ignored) {
    }

    public static OrderConsumptionResponse from(final OrderConsumption consumption) {
        final List<Line> lines = consumption.getLines().stream()
            .map(OrderConsumptionResponse::lineFrom)
            .toList();
        return new OrderConsumptionResponse(
            consumption.getId().getValue(), consumption.getOrderId(), consumption.getConsumedAt(), lines);
    }

    private static Line lineFrom(final ConsumptionLine line) {
        return new Line(
            line.getProductId(),
            line.getStockItemId() == null ? null : line.getStockItemId().getValue(),
            line.getQuantity() == null ? null : line.getQuantity().amount(),
            line.isIgnored());
    }
}
