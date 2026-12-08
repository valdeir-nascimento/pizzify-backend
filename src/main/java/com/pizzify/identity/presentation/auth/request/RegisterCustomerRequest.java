package com.pizzify.identity.presentation.auth.request;

import com.pizzify.identity.application.register.RegisterCustomerAccountCommand;

public record RegisterCustomerRequest(String loginIdentifier, String password) {

    public RegisterCustomerAccountCommand from() {
        return new RegisterCustomerAccountCommand(loginIdentifier, password);
    }
}
