package com.pizzify.inventory.application.movement.list;

import com.pizzify.inventory.application.common.InventoryRefusals;
import com.pizzify.inventory.application.common.StockMovementResponse;
import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.aggregate.StockMovement;
import com.pizzify.inventory.domain.gateway.StockItemPersistenceGateway;
import com.pizzify.inventory.domain.gateway.StockMovementQueryGateway;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListMovementsUseCaseImpl implements ListMovementsUseCase {

    private final StockItemPersistenceGateway stockItemPersistence;
    private final StockMovementQueryGateway movementQuery;

    @Override
    @Transactional(readOnly = true)
    public Result<PageResult<StockMovementResponse>> execute(final ListMovementsQuery query) {
        final StockItemId itemId = StockItemId.of(query.itemId());
        if (stockItemPersistence.findById(itemId).isEmpty()) {
            return Result.failure(InventoryRefusals.itemNotFound());
        }

        final int page = Math.max(query.page(), 0);
        final int size = query.size() <= 0 ? 20 : Math.min(query.size(), 100);

        final List<StockMovement> movements =
            movementQuery.findByItem(itemId, query.type(), query.from(), query.to(), page, size);
        final long total = movementQuery.count(itemId, query.type(), query.from(), query.to());

        final List<StockMovementResponse> content = movements.stream().map(StockMovementResponse::from).toList();

        return Result.success(PageResult.of(content, page, size, total));
    }
}
