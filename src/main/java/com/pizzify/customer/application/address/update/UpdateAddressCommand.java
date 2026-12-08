package com.pizzify.customer.application.address.update;

import com.pizzify.customer.application.common.AddressInput;
import com.pizzify.customer.application.common.AddressResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record UpdateAddressCommand(
    UUID customerId,
    UUID addressId,
    AddressInput address) implements Command<AddressResponse> {
}
