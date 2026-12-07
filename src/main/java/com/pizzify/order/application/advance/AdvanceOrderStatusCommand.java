package com.pizzify.order.application.advance;

import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record AdvanceOrderStatusCommand(UUID id) implements Command<OrderResponse> {
}
