package com.pizzify.customer.application.address.setdefault;

import com.pizzify.customer.application.common.AddressResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

/**
 * Command que define um endereço do cliente como o padrão de entrega.
 */
public record SetDefaultAddressCommand(
    UUID customerId,
    UUID addressId) implements Command<AddressResponse> {
}
