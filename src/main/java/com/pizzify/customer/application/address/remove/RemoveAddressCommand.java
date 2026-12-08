package com.pizzify.customer.application.address.remove;

import com.pizzify.shared.application.Command;

import java.util.UUID;

public record RemoveAddressCommand(
    UUID customerId,
    UUID addressId) implements Command<Void> {
}
