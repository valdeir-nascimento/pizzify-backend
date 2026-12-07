package com.pizzify.inventory.application.facade;

import com.pizzify.inventory.application.common.LowStockItemResponse;
import com.pizzify.inventory.application.common.StockItemResponse;
import com.pizzify.inventory.application.stockitem.retrieve.get.GetStockItemByIdQuery;
import com.pizzify.inventory.application.stockitem.retrieve.get.GetStockItemByIdUseCase;
import com.pizzify.inventory.application.stockitem.retrieve.list.ListStockItemsQuery;
import com.pizzify.inventory.application.stockitem.retrieve.list.ListStockItemsUseCase;
import com.pizzify.inventory.application.stockitem.retrieve.lowstock.ListLowStockQuery;
import com.pizzify.inventory.application.stockitem.retrieve.lowstock.ListLowStockUseCase;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StockItemQueryFacadeApplicationService implements StockItemQueryFacade {

    private final GetStockItemByIdUseCase getStockItemByIdUseCase;
    private final ListStockItemsUseCase listStockItemsUseCase;
    private final ListLowStockUseCase listLowStockUseCase;

    @Override
    public Result<StockItemResponse> getById(final GetStockItemByIdQuery query) {
        return getStockItemByIdUseCase.execute(query);
    }

    @Override
    public Result<PageResult<StockItemResponse>> list(final ListStockItemsQuery query) {
        return listStockItemsUseCase.execute(query);
    }

    @Override
    public Result<List<LowStockItemResponse>> listLowStock(final ListLowStockQuery query) {
        return listLowStockUseCase.execute(query);
    }
}
