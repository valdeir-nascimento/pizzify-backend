package com.pizzify.inventory.application.stockitem.deactivate;

import com.pizzify.inventory.application.common.InventoryRefusals;
import com.pizzify.inventory.application.common.StockItemResponse;
import com.pizzify.inventory.domain.aggregate.StockItem;
import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.gateway.StockItemPersistenceGateway;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DeactivateStockItemUseCaseImpl implements DeactivateStockItemUseCase {

    private final StockItemPersistenceGateway stockItemPersistence;

    @Override
    @Transactional
    public Result<StockItemResponse> execute(final DeactivateStockItemCommand command) {
        final Optional<StockItem> found = stockItemPersistence.findById(StockItemId.of(command.id()));
        if (found.isEmpty()) {
            return Result.failure(InventoryRefusals.itemNotFound());
        }

        final StockItem item = found.get();
        item.deactivate();
        stockItemPersistence.save(item);
        return Result.success(StockItemResponse.from(item));
    }
}
