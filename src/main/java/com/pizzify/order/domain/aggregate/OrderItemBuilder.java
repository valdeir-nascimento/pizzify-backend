package com.pizzify.order.domain.aggregate;

import com.pizzify.order.domain.valueobject.Money;

import java.util.UUID;

public final class OrderItemBuilder {

    private OrderItemId id;
    private UUID productId;
    private String productName;
    private Money unitPrice;
    private int quantity;
    private Money subtotal;

    OrderItemBuilder() {
    }

    public OrderItemBuilder id(final OrderItemId id) {
        this.id = id;
        return this;
    }

    public OrderItemBuilder productId(final UUID productId) {
        this.productId = productId;
        return this;
    }

    public OrderItemBuilder productName(final String productName) {
        this.productName = productName;
        return this;
    }

    public OrderItemBuilder unitPrice(final Money unitPrice) {
        this.unitPrice = unitPrice;
        return this;
    }

    public OrderItemBuilder quantity(final int quantity) {
        this.quantity = quantity;
        return this;
    }

    public OrderItemBuilder subtotal(final Money subtotal) {
        this.subtotal = subtotal;
        return this;
    }

    public OrderItem build() {
        return new OrderItem(
            id,
            productId,
            productName,
            unitPrice,
            quantity,
            subtotal
        );
    }
}
