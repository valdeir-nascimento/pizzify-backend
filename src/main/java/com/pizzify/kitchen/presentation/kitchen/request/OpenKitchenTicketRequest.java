package com.pizzify.kitchen.presentation.kitchen.request;

import com.pizzify.kitchen.application.open.OpenKitchenTicketCommand;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record OpenKitchenTicketRequest(
    @NotNull(message = "O pedido é obrigatório.")
    UUID orderId) {

    public OpenKitchenTicketCommand from() {
        return new OpenKitchenTicketCommand(orderId);
    }
}
