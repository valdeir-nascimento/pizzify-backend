package com.pizzify.inventory.domain.aggregate;

import com.pizzify.inventory.domain.enums.StockItemStatus;
import com.pizzify.inventory.domain.enums.UnitOfMeasure;
import com.pizzify.inventory.domain.valueobject.Quantity;

import java.time.Instant;

public final class StockItemBuilder {

    private StockItemId id;
    private String name;
    private UnitOfMeasure unitOfMeasure;
    private Quantity currentQuantity;
    private Quantity minimumQuantity;
    private StockItemStatus status;
    private Instant createdAt;
    private Instant updatedAt;

    StockItemBuilder() {
    }

    public StockItemBuilder id(final StockItemId id) {
        this.id = id;
        return this;
    }

    public StockItemBuilder name(final String name) {
        this.name = name;
        return this;
    }

    public StockItemBuilder unitOfMeasure(final UnitOfMeasure unitOfMeasure) {
        this.unitOfMeasure = unitOfMeasure;
        return this;
    }

    public StockItemBuilder currentQuantity(final Quantity currentQuantity) {
        this.currentQuantity = currentQuantity;
        return this;
    }

    public StockItemBuilder minimumQuantity(final Quantity minimumQuantity) {
        this.minimumQuantity = minimumQuantity;
        return this;
    }

    public StockItemBuilder status(final StockItemStatus status) {
        this.status = status;
        return this;
    }

    public StockItemBuilder createdAt(final Instant createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    public StockItemBuilder updatedAt(final Instant updatedAt) {
        this.updatedAt = updatedAt;
        return this;
    }

    public StockItem build() {
        return new StockItem(
            id,
            name,
            unitOfMeasure,
            currentQuantity,
            minimumQuantity,
            status,
            createdAt,
            updatedAt
        );
    }
}
