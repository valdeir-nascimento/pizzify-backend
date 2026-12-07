package com.pizzify.inventory.application.facade;

import com.pizzify.inventory.application.common.StockItemResponse;
import com.pizzify.inventory.application.stockitem.activate.ActivateStockItemCommand;
import com.pizzify.inventory.application.stockitem.activate.ActivateStockItemUseCase;
import com.pizzify.inventory.application.stockitem.deactivate.DeactivateStockItemCommand;
import com.pizzify.inventory.application.stockitem.deactivate.DeactivateStockItemUseCase;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StockItemLifecycleFacadeApplicationService implements StockItemLifecycleFacade {

    private final ActivateStockItemUseCase activateStockItemUseCase;
    private final DeactivateStockItemUseCase deactivateStockItemUseCase;

    @Override
    public Result<StockItemResponse> activate(final ActivateStockItemCommand command) {
        return activateStockItemUseCase.execute(command);
    }

    @Override
    public Result<StockItemResponse> deactivate(final DeactivateStockItemCommand command) {
        return deactivateStockItemUseCase.execute(command);
    }
}
