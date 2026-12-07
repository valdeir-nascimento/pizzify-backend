package com.pizzify.inventory.application.consumption.register;

import com.pizzify.inventory.application.common.InventoryRefusals;
import com.pizzify.inventory.application.common.OrderConsumptionResponse;
import com.pizzify.inventory.domain.aggregate.Recipe;
import com.pizzify.inventory.domain.aggregate.RecipeItem;
import com.pizzify.inventory.domain.aggregate.StockItem;
import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.gateway.OrderConsumptionPersistenceGateway;
import com.pizzify.inventory.domain.gateway.OrderItemsGateway;
import com.pizzify.inventory.domain.gateway.RecipePersistenceGateway;
import com.pizzify.inventory.domain.gateway.StockItemPersistenceGateway;
import com.pizzify.inventory.domain.gateway.StockMovementPersistenceGateway;
import com.pizzify.inventory.domain.gateway.view.OrderItemsView;
import com.pizzify.inventory.domain.gateway.view.OrderLineView;
import com.pizzify.inventory.domain.service.OrderConsumptionService;
import com.pizzify.inventory.domain.service.OrderConsumptionService.ConsumptionResult;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Registra a baixa de insumos de um pedido: lê os itens pela ACL do order (005), aplica as fichas técnicas e
 * gera as saídas. Dedup por pedido ({@code existsByOrderId}). <b>Não</b> escreve no order (ortogonalidade): sem porta de saída e sem {@code try/catch}. A baixa nunca é recusada por saldo (permite
 * ruptura).
 */
@Service
@RequiredArgsConstructor
public class RegisterOrderConsumptionUseCaseImpl implements RegisterOrderConsumptionUseCase {

    private final OrderItemsGateway orderItems;
    private final RecipePersistenceGateway recipePersistence;
    private final StockItemPersistenceGateway stockItemPersistence;
    private final StockMovementPersistenceGateway movementPersistence;
    private final OrderConsumptionPersistenceGateway consumptionPersistence;
    private final OrderConsumptionService orderConsumptionService;

    @Override
    @Transactional
    public Result<OrderConsumptionResponse> execute(final RegisterOrderConsumptionCommand command) {
        final UUID orderId = command.orderId();

        if (consumptionPersistence.existsByOrderId(orderId)) {
            return Result.failure(InventoryRefusals.consumptionAlreadyExists());
        }

        final Optional<OrderItemsView> found = orderItems.find(orderId);
        if (found.isEmpty()) {
            return Result.failure(InventoryRefusals.orderNotFound());
        }
        final OrderItemsView order = found.get();

        final Map<UUID, Recipe> recipes = new HashMap<>();
        final Map<StockItemId, StockItem> items = new HashMap<>();
        for (final OrderLineView line : order.lines()) {
            if (recipes.containsKey(line.productId())) {
                continue;
            }
            recipePersistence.findByProductId(line.productId()).ifPresent(recipe -> {
                recipes.put(line.productId(), recipe);
                for (final RecipeItem recipeItem : recipe.getItems()) {
                    items.computeIfAbsent(recipeItem.getStockItemId(),
                        id -> stockItemPersistence.findById(id).orElse(null));
                }
            });
        }

        items.values().removeIf(item -> item == null);

        final ConsumptionResult result = orderConsumptionService.consume(order, recipes, items);

        movementPersistence.saveAll(result.movements());
        result.debitedItems().forEach(stockItemPersistence::save);
        consumptionPersistence.save(result.consumption());

        return Result.success(OrderConsumptionResponse.from(result.consumption()));
    }
}
