package com.pizzify.inventory.domain.service;

import com.pizzify.inventory.domain.aggregate.*;
import com.pizzify.inventory.domain.gateway.view.OrderItemsView;
import com.pizzify.inventory.domain.gateway.view.OrderLineView;
import com.pizzify.inventory.domain.valueobject.Quantity;

import java.util.*;

public class OrderConsumptionService {

    /**
     * @param order     itens do pedido (da ACL)
     * @param recipes   ficha por produto (produto sem ficha é ignorado)
     * @param itemsById insumos referenciados pelas fichas, um objeto por insumo (débito acumulado)
     */
    public ConsumptionResult consume(
        final OrderItemsView order,
        final Map<UUID, Recipe> recipes,
        final Map<StockItemId, StockItem> itemsById) {

        final List<ConsumptionLine> lines = new ArrayList<>();
        final List<StockMovement> movements = new ArrayList<>();
        final Map<StockItemId, StockItem> touched = new LinkedHashMap<>();

        for (final OrderLineView line : order.lines()) {
            final Recipe recipe = recipes.get(line.productId());
            if (recipe == null) {
                lines.add(ConsumptionLine.ignored(line.productId()));
                continue;
            }
            for (final RecipeItem recipeItem : recipe.getItems()) {
                final StockItemId stockItemId = recipeItem.getStockItemId();
                final StockItem item = itemsById.get(stockItemId);
                if (item == null) {
                    continue;
                }
                final Quantity consumed = recipeItem.getQuantityPerUnit().multiply(line.quantity());
                item.consumeForProduction(consumed);
                touched.put(stockItemId, item);
                movements.add(StockMovement.issueForOrder(stockItemId, consumed, order.orderId(), line.productId()));
                lines.add(ConsumptionLine.consumed(line.productId(), stockItemId, consumed));
            }
        }

        final OrderConsumption consumption = OrderConsumption.of(order.orderId(), lines);
        final List<StockItemId> ruptured = touched.values().stream()
            .filter(item -> item.getCurrentQuantity().isNegative())
            .map(StockItem::getId)
            .toList();

        return new ConsumptionResult(consumption, List.copyOf(touched.values()), movements, ruptured);
    }

    /**
     * Resultado da baixa: o snapshot, os insumos debitados a persistir, as movimentações a persistir e os
     * insumos que ficaram em ruptura (saldo negativo).
     */
    public record ConsumptionResult(
        OrderConsumption consumption,
        List<StockItem> debitedItems,
        List<StockMovement> movements,
        List<StockItemId> ruptured) {
    }
}
