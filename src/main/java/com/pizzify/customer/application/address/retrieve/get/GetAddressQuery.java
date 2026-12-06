package com.pizzify.customer.application.address.retrieve.get;

import com.pizzify.customer.application.common.AddressResponse;
import com.pizzify.shared.application.Query;

import java.util.UUID;

/**
 * Query que consulta um endereço específico de um cliente pelo seu identificador.
 */
public record GetAddressQuery(
    UUID customerId,
    UUID addressId) implements Query<AddressResponse> {
}
