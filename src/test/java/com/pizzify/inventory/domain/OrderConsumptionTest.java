package com.pizzify.inventory.domain;

import com.pizzify.inventory.domain.aggregate.ConsumptionLine;
import com.pizzify.inventory.domain.aggregate.OrderConsumption;
import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.valueobject.Quantity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("OrderConsumption aggregate")
class OrderConsumptionTest {

    @Test
    @DisplayName("of builds a snapshot with consumed and ignored lines")
    void givenLines_whenBuilding_thenSnapshotHoldsThem() {
        final UUID orderId = UUID.randomUUID();
        final UUID productWithRecipe = UUID.randomUUID();
        final UUID productWithoutRecipe = UUID.randomUUID();
        final StockItemId flour = StockItemId.newId();

        final OrderConsumption consumption = OrderConsumption.of(orderId, List.of(
            ConsumptionLine.consumed(productWithRecipe, flour, Quantity.of(new BigDecimal("0.600"))),
            ConsumptionLine.ignored(productWithoutRecipe)));

        assertThat(consumption.getId()).isNotNull();
        assertThat(consumption.getOrderId()).isEqualTo(orderId);
        assertThat(consumption.getConsumedAt()).isNotNull();
        assertThat(consumption.getLines()).hasSize(2);

        final ConsumptionLine consumed = consumption.getLines().getFirst();
        assertThat(consumed.isIgnored()).isFalse();
        assertThat(consumed.getStockItemId()).isEqualTo(flour);
        assertThat(consumed.getQuantity()).isEqualTo(Quantity.of(new BigDecimal("0.600")));

        final ConsumptionLine ignored = consumption.getLines().get(1);
        assertThat(ignored.isIgnored()).isTrue();
        assertThat(ignored.getStockItemId()).isNull();
        assertThat(ignored.getQuantity()).isNull();
        assertThat(ignored.getProductId()).isEqualTo(productWithoutRecipe);
    }
}
