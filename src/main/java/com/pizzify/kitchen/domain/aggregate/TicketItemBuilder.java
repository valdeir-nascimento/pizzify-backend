package com.pizzify.kitchen.domain.aggregate;

import java.util.UUID;

public final class TicketItemBuilder {

    private TicketItemId id;
    private UUID productId;
    private String productName;
    private int quantity;

    TicketItemBuilder() {
    }

    public TicketItemBuilder id(final TicketItemId id) {
        this.id = id;
        return this;
    }

    public TicketItemBuilder productId(final UUID productId) {
        this.productId = productId;
        return this;
    }

    public TicketItemBuilder productName(final String productName) {
        this.productName = productName;
        return this;
    }

    public TicketItemBuilder quantity(final int quantity) {
        this.quantity = quantity;
        return this;
    }

    public TicketItem build() {
        return new TicketItem(id, productId, productName, quantity);
    }
}
