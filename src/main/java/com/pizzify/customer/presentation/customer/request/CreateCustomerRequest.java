package com.pizzify.customer.presentation.customer.request;

import com.pizzify.customer.application.create.CreateCustomerCommand;

import java.util.List;

public record CreateCustomerRequest(
    String name,
    String email,
    String phone,
    List<AddressRequest> addresses
) {

    public CreateCustomerCommand from() {
        return new CreateCustomerCommand(name, email, phone, AddressRequest.from(addresses));
    }
}
