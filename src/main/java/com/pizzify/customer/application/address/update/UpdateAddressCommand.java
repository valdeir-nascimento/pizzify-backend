package com.pizzify.customer.application.address.update;

import com.pizzify.customer.application.common.AddressInput;
import com.pizzify.customer.application.common.AddressResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

/**
 * Command de atualização de um endereço existente de um cliente, preservando a identidade do endereço.
 */
public record UpdateAddressCommand(
    UUID customerId,
    UUID addressId,
    AddressInput address) implements Command<AddressResponse> {
}
