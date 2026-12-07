package com.pizzify.inventory.application.facade;

import com.pizzify.inventory.application.common.StockItemResponse;
import com.pizzify.inventory.application.stockitem.create.CreateStockItemCommand;
import com.pizzify.inventory.application.stockitem.create.CreateStockItemUseCase;
import com.pizzify.inventory.application.stockitem.update.UpdateStockItemCommand;
import com.pizzify.inventory.application.stockitem.update.UpdateStockItemUseCase;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StockItemRegistrationFacadeApplicationService implements StockItemRegistrationFacade {

    private final CreateStockItemUseCase createStockItemUseCase;
    private final UpdateStockItemUseCase updateStockItemUseCase;

    @Override
    public Result<StockItemResponse> create(final CreateStockItemCommand command) {
        return createStockItemUseCase.execute(command);
    }

    @Override
    public Result<StockItemResponse> update(final UpdateStockItemCommand command) {
        return updateStockItemUseCase.execute(command);
    }
}
