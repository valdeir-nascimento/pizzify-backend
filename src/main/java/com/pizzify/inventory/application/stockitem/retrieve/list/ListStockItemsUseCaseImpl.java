package com.pizzify.inventory.application.stockitem.retrieve.list;

import com.pizzify.inventory.application.common.StockItemResponse;
import com.pizzify.inventory.domain.aggregate.StockItem;
import com.pizzify.inventory.domain.gateway.StockItemQueryGateway;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListStockItemsUseCaseImpl implements ListStockItemsUseCase {

    private final StockItemQueryGateway stockItemQuery;

    @Override
    @Transactional(readOnly = true)
    public Result<PageResult<StockItemResponse>> execute(final ListStockItemsQuery query) {
        final int page = Math.max(query.page(), 0);
        final int size = query.size() <= 0 ? 20 : Math.min(query.size(), 100);
        final String name = (query.name() == null || query.name().isBlank()) ? null : query.name().trim();

        final List<StockItem> items = stockItemQuery.findAll(query.status(), name, page, size);
        final long total = stockItemQuery.count(query.status(), name);

        final List<StockItemResponse> content = items.stream().map(StockItemResponse::from).toList();

        return Result.success(PageResult.of(content, page, size, total));
    }
}
