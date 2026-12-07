package com.pizzify.inventory.application.stockitem.create;

import com.pizzify.inventory.application.common.InventoryRefusals;
import com.pizzify.inventory.application.common.StockItemResponse;
import com.pizzify.inventory.domain.aggregate.StockItem;
import com.pizzify.inventory.domain.gateway.StockItemPersistenceGateway;
import com.pizzify.inventory.domain.service.StockItemUniquenessService;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateStockItemUseCaseImpl implements CreateStockItemUseCase {

    private final StockItemPersistenceGateway stockItemPersistence;
    private final StockItemUniquenessService stockItemUniqueness;

    @Override
    @Transactional
    public Result<StockItemResponse> execute(final CreateStockItemCommand command) {
        final Notification notification = Notification.create();

        final StockItem item = notification.validate(() -> {
            final StockItem created = StockItem.create(
                command.name(),
                command.unitOfMeasure(),
                command.minimumQuantity()
            );
            stockItemUniqueness.requireNameAvailable(created.getName());
            return created;
        });

        if (notification.hasErrors()) {
            return Result.failure(InventoryRefusals.from(notification));
        }

        stockItemPersistence.save(item);
        return Result.success(StockItemResponse.from(item));
    }
}
