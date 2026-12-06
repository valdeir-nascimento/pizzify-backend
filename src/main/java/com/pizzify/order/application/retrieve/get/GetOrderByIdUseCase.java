package com.pizzify.order.application.retrieve.get;

import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.shared.application.QueryUseCase;

public interface GetOrderByIdUseCase extends QueryUseCase<GetOrderByIdQuery, OrderResponse> {
}
