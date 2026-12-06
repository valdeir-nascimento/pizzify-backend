package com.pizzify.customer.application.retrieve.get;

import com.pizzify.customer.application.common.CustomerResponse;
import com.pizzify.shared.application.Query;

import java.util.UUID;

public record GetCustomerByIdQuery(UUID id) implements Query<CustomerResponse> {
}
