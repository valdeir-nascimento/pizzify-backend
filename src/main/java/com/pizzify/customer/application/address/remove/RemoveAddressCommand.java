package com.pizzify.customer.application.address.remove;

import com.pizzify.shared.application.Command;

import java.util.UUID;

/**
 * Command de remoção de um endereço de um cliente.
 */
public record RemoveAddressCommand(
    UUID customerId,
    UUID addressId) implements Command<Void> {
}
