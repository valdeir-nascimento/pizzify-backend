package com.pizzify.order.application.advance;

import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.shared.application.CommandUseCase;

public interface AdvanceOrderStatusUseCase extends CommandUseCase<AdvanceOrderStatusCommand, OrderResponse> {
}
