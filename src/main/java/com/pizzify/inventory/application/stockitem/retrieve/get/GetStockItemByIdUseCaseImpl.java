package com.pizzify.inventory.application.stockitem.retrieve.get;

import com.pizzify.inventory.application.common.InventoryRefusals;
import com.pizzify.inventory.application.common.StockItemResponse;
import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.gateway.StockItemPersistenceGateway;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetStockItemByIdUseCaseImpl implements GetStockItemByIdUseCase {

    private final StockItemPersistenceGateway stockItemPersistence;

    @Override
    @Transactional(readOnly = true)
    public Result<StockItemResponse> execute(final GetStockItemByIdQuery query) {
        return stockItemPersistence.findById(StockItemId.of(query.id()))
            .map(item -> Result.success(StockItemResponse.from(item)))
            .orElseGet(() -> Result.failure(InventoryRefusals.itemNotFound()));
    }
}
