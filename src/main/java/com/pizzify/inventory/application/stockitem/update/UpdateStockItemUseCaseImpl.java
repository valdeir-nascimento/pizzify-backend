package com.pizzify.inventory.application.stockitem.update;

import com.pizzify.inventory.application.common.InventoryRefusals;
import com.pizzify.inventory.application.common.StockItemResponse;
import com.pizzify.inventory.domain.aggregate.StockItem;
import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.gateway.StockItemPersistenceGateway;
import com.pizzify.inventory.domain.service.StockItemUniquenessService;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UpdateStockItemUseCaseImpl implements UpdateStockItemUseCase {

    private final StockItemPersistenceGateway stockItemPersistence;
    private final StockItemUniquenessService stockItemUniqueness;

    @Override
    @Transactional
    public Result<StockItemResponse> execute(final UpdateStockItemCommand command) {
        final Optional<StockItem> found = stockItemPersistence.findById(StockItemId.of(command.id()));
        if (found.isEmpty()) {
            return Result.failure(InventoryRefusals.itemNotFound());
        }

        final StockItem item = found.get();
        final String previousName = item.getName();

        final Notification notification = Notification.create();
        notification.validate(() -> {
            item.updateDetails(command.name(), command.unitOfMeasure(), command.minimumQuantity());
            if (!item.getName().equalsIgnoreCase(previousName)) {
                stockItemUniqueness.requireNameAvailable(item.getName());
            }
            return null;
        });

        if (notification.hasErrors()) {
            return Result.failure(InventoryRefusals.from(notification));
        }

        stockItemPersistence.save(item);
        return Result.success(StockItemResponse.from(item));
    }
}
