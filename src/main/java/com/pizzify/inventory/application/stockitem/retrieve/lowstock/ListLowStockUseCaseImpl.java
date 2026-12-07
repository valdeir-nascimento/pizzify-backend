package com.pizzify.inventory.application.stockitem.retrieve.lowstock;

import com.pizzify.inventory.application.common.LowStockItemResponse;
import com.pizzify.inventory.domain.gateway.StockItemQueryGateway;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListLowStockUseCaseImpl implements ListLowStockUseCase {

    private final StockItemQueryGateway stockItemQuery;

    @Override
    @Transactional(readOnly = true)
    public Result<List<LowStockItemResponse>> execute(final ListLowStockQuery query) {
        final List<LowStockItemResponse> content = stockItemQuery.findBelowMinimum().stream()
            .map(LowStockItemResponse::from)
            .toList();
        return Result.success(content);
    }
}
