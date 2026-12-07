package com.pizzify.order.application.place;

import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.shared.application.Command;

import java.util.List;
import java.util.UUID;

public record PlaceOrderCommand(
    UUID customerId,
    String deliveryType,
    UUID addressId,
    List<PlaceOrderItemCommand> items
) implements Command<OrderResponse> {
}
