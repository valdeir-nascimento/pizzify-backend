package com.pizzify.kitchen.domain.aggregate;

import com.pizzify.kitchen.domain.enums.ProductionStatus;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public final class KitchenTicketBuilder {

    private KitchenTicketId id;
    private UUID orderId;
    private List<TicketItem> items;
    private ProductionStatus status;
    private Instant openedAt;
    private Instant startedAt;
    private Instant readyAt;
    private Instant cancelledAt;

    KitchenTicketBuilder() {
    }

    public KitchenTicketBuilder id(final KitchenTicketId id) {
        this.id = id;
        return this;
    }

    public KitchenTicketBuilder orderId(final UUID orderId) {
        this.orderId = orderId;
        return this;
    }

    public KitchenTicketBuilder items(final List<TicketItem> items) {
        this.items = items;
        return this;
    }

    public KitchenTicketBuilder status(final ProductionStatus status) {
        this.status = status;
        return this;
    }

    public KitchenTicketBuilder openedAt(final Instant openedAt) {
        this.openedAt = openedAt;
        return this;
    }

    public KitchenTicketBuilder startedAt(final Instant startedAt) {
        this.startedAt = startedAt;
        return this;
    }

    public KitchenTicketBuilder readyAt(final Instant readyAt) {
        this.readyAt = readyAt;
        return this;
    }

    public KitchenTicketBuilder cancelledAt(final Instant cancelledAt) {
        this.cancelledAt = cancelledAt;
        return this;
    }

    public KitchenTicket build() {
        final List<TicketItem> safeItems = items == null
            ? List.of()
            : Collections.unmodifiableList(new ArrayList<>(items));
        return new KitchenTicket(
            id,
            orderId,
            safeItems,
            status,
            openedAt,
            startedAt,
            readyAt,
            cancelledAt
        );
    }
}
