package com.pizzify.inventory.domain.aggregate;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public final class OrderConsumptionBuilder {

    private OrderConsumptionId id;
    private UUID orderId;
    private List<ConsumptionLine> lines;
    private Instant consumedAt;

    OrderConsumptionBuilder() {
    }

    public OrderConsumptionBuilder id(final OrderConsumptionId id) {
        this.id = id;
        return this;
    }

    public OrderConsumptionBuilder orderId(final UUID orderId) {
        this.orderId = orderId;
        return this;
    }

    public OrderConsumptionBuilder lines(final List<ConsumptionLine> lines) {
        this.lines = lines;
        return this;
    }

    public OrderConsumptionBuilder consumedAt(final Instant consumedAt) {
        this.consumedAt = consumedAt;
        return this;
    }

    public OrderConsumption build() {
        final List<ConsumptionLine> safeLines = lines == null
            ? List.of()
            : Collections.unmodifiableList(new ArrayList<>(lines));
        return new OrderConsumption(id, orderId, safeLines, consumedAt);
    }
}
