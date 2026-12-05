package com.pizzify.order.application.cancel;

import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record CancelOrderCommand(UUID id) implements Command<OrderResponse> {
}
