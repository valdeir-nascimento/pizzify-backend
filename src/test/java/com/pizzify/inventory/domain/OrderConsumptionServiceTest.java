package com.pizzify.inventory.domain;

import com.pizzify.inventory.domain.aggregate.ConsumptionLine;
import com.pizzify.inventory.domain.aggregate.Recipe;
import com.pizzify.inventory.domain.aggregate.RecipeItem;
import com.pizzify.inventory.domain.aggregate.StockItem;
import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.gateway.view.OrderItemsView;
import com.pizzify.inventory.domain.gateway.view.OrderLineView;
import com.pizzify.inventory.domain.service.OrderConsumptionService;
import com.pizzify.inventory.domain.service.OrderConsumptionService.ConsumptionResult;
import com.pizzify.inventory.domain.valueobject.Quantity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.pizzify.inventory.support.StockItemTestDataBuilder.aStockItem;
import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("OrderConsumptionService")
class OrderConsumptionServiceTest {

    private final OrderConsumptionService service = new OrderConsumptionService();

    private Recipe recipe(final UUID productId, final StockItemId stockItemId, final String qtyPerUnit) {
        return Recipe.define(productId, List.of(RecipeItem.of(stockItemId, Quantity.of(new BigDecimal(qtyPerUnit)))));
    }

    @Test
    @DisplayName("Applies the recipe, debits the balance (allowing rupture) and ignores products without recipe")
    void givenRecipesAndItems_whenConsuming_thenDebitedAndIgnored() {
        final UUID orderId = UUID.randomUUID();
        final UUID pizza = UUID.randomUUID();
        final UUID drink = UUID.randomUUID();
        final StockItemId flourId = StockItemId.newId();
        final StockItem flour = aStockItem().withId(flourId).withCurrentQuantity(new BigDecimal("0.500")).build();

        final OrderItemsView order = new OrderItemsView(orderId, "CONFIRMED",
            List.of(new OrderLineView(pizza, 3), new OrderLineView(drink, 1)));

        final ConsumptionResult result = service.consume(
            order,
            Map.of(pizza, recipe(pizza, flourId, "0.200")),
            Map.of(flourId, flour));

        // 3 pizzas × 0.200 = 0.600 de farinha; 0.500 − 0.600 = −0.100 (ruptura permitida).
        assertThat(flour.getCurrentQuantity()).isEqualTo(Quantity.ofTrusted(new BigDecimal("-0.100")));
        assertThat(result.ruptured()).containsExactly(flourId);
        assertThat(result.movements()).hasSize(1);
        assertThat(result.movements().getFirst().getQuantity()).isEqualTo(Quantity.of(new BigDecimal("0.600")));
        assertThat(result.debitedItems()).containsExactly(flour);

        final List<ConsumptionLine> lines = result.consumption().getLines();
        assertThat(lines).hasSize(2);
        assertThat(lines.stream().filter(ConsumptionLine::isIgnored).count()).isEqualTo(1);
        assertThat(lines.stream().filter(l -> !l.isIgnored()).findFirst().orElseThrow().getQuantity())
            .isEqualTo(Quantity.of(new BigDecimal("0.600")));
    }

    @Test
    @DisplayName("Aggregates the debit of the same stock item across products")
    void givenSameItemInTwoProducts_whenConsuming_thenDebitAggregated() {
        final UUID orderId = UUID.randomUUID();
        final UUID pizza = UUID.randomUUID();
        final UUID calzone = UUID.randomUUID();
        final StockItemId flourId = StockItemId.newId();
        final StockItem flour = aStockItem().withId(flourId).withCurrentQuantity(new BigDecimal("1.000")).build();

        final OrderItemsView order = new OrderItemsView(orderId, "CONFIRMED",
            List.of(new OrderLineView(pizza, 2), new OrderLineView(calzone, 1)));

        final ConsumptionResult result = service.consume(
            order,
            Map.of(pizza, recipe(pizza, flourId, "0.200"), calzone, recipe(calzone, flourId, "0.100")),
            Map.of(flourId, flour));

        // 2×0.200 + 1×0.100 = 0.500; 1.000 − 0.500 = 0.500.
        assertThat(flour.getCurrentQuantity()).isEqualTo(Quantity.of(new BigDecimal("0.500")));
        assertThat(result.ruptured()).isEmpty();
        assertThat(result.movements()).hasSize(2);
        assertThat(result.debitedItems()).containsExactly(flour);
    }
}
