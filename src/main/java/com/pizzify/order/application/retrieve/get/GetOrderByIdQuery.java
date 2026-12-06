package com.pizzify.order.application.retrieve.get;

import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.shared.application.Query;

import java.util.UUID;

public record GetOrderByIdQuery(UUID id) implements Query<OrderResponse> {
}
