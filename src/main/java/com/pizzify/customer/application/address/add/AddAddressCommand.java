package com.pizzify.customer.application.address.add;

import com.pizzify.customer.application.common.AddressInput;
import com.pizzify.customer.application.common.AddressResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

/**
 * Command de adição de um endereço de entrega a um cliente.
 */
public record AddAddressCommand(
    UUID customerId,
    AddressInput address) implements Command<AddressResponse> {
}
