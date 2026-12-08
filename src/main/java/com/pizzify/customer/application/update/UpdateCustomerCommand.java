package com.pizzify.customer.application.update;

import com.pizzify.customer.application.common.CustomerResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record UpdateCustomerCommand(
    UUID id,
    String name,
    String email,
    String phone) implements Command<CustomerResponse> {
}
