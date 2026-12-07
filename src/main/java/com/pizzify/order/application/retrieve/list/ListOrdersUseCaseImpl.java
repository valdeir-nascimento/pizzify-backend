package com.pizzify.order.application.retrieve.list;

import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.order.domain.aggregate.Order;
import com.pizzify.order.domain.gateway.OrderQueryGateway;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListOrdersUseCaseImpl implements ListOrdersUseCase {

    private final OrderQueryGateway orderQuery;

    @Override
    @Transactional(readOnly = true)
    public Result<PageResult<OrderResponse>> execute(final ListOrdersQuery query) {
        final int page = Math.max(query.page(), 0);
        final int size = query.size() <= 0 ? 20 : Math.min(query.size(), 100);

        final List<Order> orders = orderQuery.findAll(query.customerId(), query.status(), page, size);
        final long total = orderQuery.count(query.customerId(), query.status());

        final List<OrderResponse> content = orders.stream().map(OrderResponse::from).toList();

        return Result.success(PageResult.of(content, page, size, total));
    }
}
