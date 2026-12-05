package com.pizzify.order.application.cancel;

import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.shared.application.CommandUseCase;

public interface CancelOrderUseCase extends CommandUseCase<CancelOrderCommand, OrderResponse> {
}
