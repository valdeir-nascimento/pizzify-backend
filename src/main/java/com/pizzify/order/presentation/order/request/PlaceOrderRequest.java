package com.pizzify.order.presentation.order.request;

import com.pizzify.order.application.place.PlaceOrderCommand;
import com.pizzify.order.application.place.PlaceOrderItemCommand;

import java.util.List;
import java.util.UUID;

public record PlaceOrderRequest(
    UUID customerId,
    String deliveryType,
    UUID addressId,
    List<Item> items) {

    public record Item(UUID productId, int quantity) {
    }

    public PlaceOrderCommand from() {
        final List<PlaceOrderItemCommand> commandItems = items == null
            ? List.of()
            : items.stream().map(item -> new PlaceOrderItemCommand(item.productId(), item.quantity())).toList();
        return new PlaceOrderCommand(customerId, deliveryType, addressId, commandItems);
    }
}
