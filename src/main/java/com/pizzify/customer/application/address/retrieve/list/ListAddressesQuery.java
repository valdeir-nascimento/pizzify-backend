package com.pizzify.customer.application.address.retrieve.list;

import com.pizzify.customer.application.common.AddressResponse;
import com.pizzify.shared.application.Query;

import java.util.List;
import java.util.UUID;

public record ListAddressesQuery(UUID customerId) implements Query<List<AddressResponse>> {
}
