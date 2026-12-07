package com.pizzify.inventory.application.facade;

import com.pizzify.inventory.application.common.StockMovementResponse;
import com.pizzify.inventory.application.movement.list.ListMovementsQuery;
import com.pizzify.inventory.application.movement.list.ListMovementsUseCase;
import com.pizzify.inventory.application.stockitem.adjust.AdjustStockCommand;
import com.pizzify.inventory.application.stockitem.adjust.AdjustStockUseCase;
import com.pizzify.inventory.application.stockitem.registermovement.RegisterStockMovementCommand;
import com.pizzify.inventory.application.stockitem.registermovement.RegisterStockMovementUseCase;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StockMovementFacadeApplicationService implements StockMovementFacade {

    private final RegisterStockMovementUseCase registerStockMovementUseCase;
    private final AdjustStockUseCase adjustStockUseCase;
    private final ListMovementsUseCase listMovementsUseCase;

    @Override
    public Result<StockMovementResponse> registerMovement(final RegisterStockMovementCommand command) {
        return registerStockMovementUseCase.execute(command);
    }

    @Override
    public Result<StockMovementResponse> adjust(final AdjustStockCommand command) {
        return adjustStockUseCase.execute(command);
    }

    @Override
    public Result<PageResult<StockMovementResponse>> listMovements(final ListMovementsQuery query) {
        return listMovementsUseCase.execute(query);
    }
}
