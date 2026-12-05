package com.pizzify.order.application.place;

import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.shared.application.CommandUseCase;

public interface PlaceOrderUseCase extends CommandUseCase<PlaceOrderCommand, OrderResponse> {
}
