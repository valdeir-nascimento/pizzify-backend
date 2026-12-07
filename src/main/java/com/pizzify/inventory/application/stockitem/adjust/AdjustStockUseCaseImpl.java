package com.pizzify.inventory.application.stockitem.adjust;

import com.pizzify.inventory.application.common.InventoryRefusals;
import com.pizzify.inventory.application.common.StockMovementResponse;
import com.pizzify.inventory.domain.aggregate.StockItem;
import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.aggregate.StockMovement;
import com.pizzify.inventory.domain.gateway.StockItemPersistenceGateway;
import com.pizzify.inventory.domain.gateway.StockMovementPersistenceGateway;
import com.pizzify.inventory.domain.valueobject.Quantity;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AdjustStockUseCaseImpl implements AdjustStockUseCase {

    private final StockItemPersistenceGateway stockItemPersistence;
    private final StockMovementPersistenceGateway movementPersistence;

    @Override
    @Transactional
    public Result<StockMovementResponse> execute(final AdjustStockCommand command) {
        final Optional<StockItem> found = stockItemPersistence.findById(StockItemId.of(command.itemId()));
        if (found.isEmpty()) {
            return Result.failure(InventoryRefusals.itemNotFound());
        }

        final StockItem item = found.get();
        final Notification notification = Notification.create();

        final StockMovement movement = notification.validate(() -> {
            item.requireActive();
            final Quantity counted = StockMovement.quantityOf(command.countedQuantity());
            final StockMovement built = StockMovement.adjustment(item.getId(), counted, command.reason());
            item.adjustTo(counted);
            return built;
        });

        if (notification.hasErrors()) {
            return Result.failure(InventoryRefusals.from(notification));
        }

        stockItemPersistence.save(item);
        movementPersistence.save(movement);
        return Result.success(StockMovementResponse.from(movement));
    }
}
