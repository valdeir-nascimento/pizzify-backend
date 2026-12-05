package com.pizzify.order.application.get;

import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.shared.application.QueryUseCase;

public interface GetOrderByIdUseCase extends QueryUseCase<GetOrderByIdQuery, OrderResponse> {
}
