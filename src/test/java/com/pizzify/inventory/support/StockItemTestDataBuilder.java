package com.pizzify.inventory.support;

import com.pizzify.inventory.application.common.StockItemResponse;
import com.pizzify.inventory.domain.aggregate.StockItem;
import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.enums.StockItemStatus;
import com.pizzify.inventory.domain.enums.UnitOfMeasure;
import com.pizzify.inventory.domain.valueobject.Quantity;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Test Data Builder do agregado {@link StockItem}: monta um insumo já existente (reconstituído) com valores
 * padrão válidos, sobrescritos de forma fluente só onde o teste se importa.
 */
public final class StockItemTestDataBuilder {

    private StockItemId id = StockItemId.newId();
    private String name = "Farinha de Trigo";
    private UnitOfMeasure unitOfMeasure = UnitOfMeasure.KILOGRAM;
    private Quantity currentQuantity = Quantity.ZERO;
    private Quantity minimumQuantity = Quantity.of(new BigDecimal("5.000"));
    private StockItemStatus status = StockItemStatus.ACTIVE;
    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    private StockItemTestDataBuilder() {
    }

    public static StockItemTestDataBuilder aStockItem() {
        return new StockItemTestDataBuilder();
    }

    public StockItemTestDataBuilder withId(final StockItemId id) {
        this.id = id;
        return this;
    }

    public StockItemTestDataBuilder withName(final String name) {
        this.name = name;
        return this;
    }

    public StockItemTestDataBuilder withUnit(final UnitOfMeasure unitOfMeasure) {
        this.unitOfMeasure = unitOfMeasure;
        return this;
    }

    public StockItemTestDataBuilder withCurrentQuantity(final BigDecimal amount) {
        this.currentQuantity = Quantity.ofTrusted(amount);
        return this;
    }

    public StockItemTestDataBuilder withMinimumQuantity(final BigDecimal amount) {
        this.minimumQuantity = Quantity.of(amount);
        return this;
    }

    public StockItemTestDataBuilder active() {
        this.status = StockItemStatus.ACTIVE;
        return this;
    }

    public StockItemTestDataBuilder inactive() {
        this.status = StockItemStatus.INACTIVE;
        return this;
    }

    public StockItem build() {
        return StockItem.builder()
            .id(id)
            .name(name)
            .unitOfMeasure(unitOfMeasure)
            .currentQuantity(currentQuantity)
            .minimumQuantity(minimumQuantity)
            .status(status)
            .createdAt(createdAt)
            .updatedAt(updatedAt)
            .build();
    }

    public StockItemResponse buildResponse() {
        return StockItemResponse.from(build());
    }
}
