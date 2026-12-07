package com.pizzify.order.application.retrieve.list;

import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.QueryUseCase;

public interface ListOrdersUseCase extends QueryUseCase<ListOrdersQuery, PageResult<OrderResponse>> {
}
