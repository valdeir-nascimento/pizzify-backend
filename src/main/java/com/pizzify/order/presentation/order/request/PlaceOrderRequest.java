package com.pizzify.order.presentation.order.request;

import com.pizzify.order.application.place.PlaceOrderCommand;
import com.pizzify.order.application.place.PlaceOrderItemCommand;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;
import java.util.UUID;

public record PlaceOrderRequest(
    @NotNull(message = "O cliente é obrigatório.")
    UUID customerId,

    @NotBlank(message = "O tipo de entrega é obrigatório.")
    String deliveryType,

    UUID addressId,

    @NotEmpty(message = "Ao menos um item é obrigatório.")
    @Valid
    List<Item> items) {

    public record Item(
        @NotNull(message = "O produto é obrigatório.")
        UUID productId,

        @Positive(message = "A quantidade deve ser positiva.")
        int quantity
    ) {
    }

    public PlaceOrderCommand from() {
        final List<PlaceOrderItemCommand> commandItems = items == null
            ? List.of()
            : items.stream().map(item -> new PlaceOrderItemCommand(item.productId(), item.quantity())).toList();
        return new PlaceOrderCommand(customerId, deliveryType, addressId, commandItems);
    }
}
