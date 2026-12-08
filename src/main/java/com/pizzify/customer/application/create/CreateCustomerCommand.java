package com.pizzify.customer.application.create;

import com.pizzify.customer.application.common.AddressInput;
import com.pizzify.customer.application.common.CustomerResponse;
import com.pizzify.shared.application.Command;

import java.util.List;

public record CreateCustomerCommand(
    String name,
    String email,
    String phone,
    List<AddressInput> addresses) implements Command<CustomerResponse> {
}
