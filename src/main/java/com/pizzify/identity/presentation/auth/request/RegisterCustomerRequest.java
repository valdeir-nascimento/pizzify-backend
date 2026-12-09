package com.pizzify.identity.presentation.auth.request;

import com.pizzify.identity.application.register.RegisterCustomerAccountCommand;

import jakarta.validation.constraints.NotBlank;

public record RegisterCustomerRequest(
    @NotBlank(message = "O identificador de login é obrigatório.")
    String loginIdentifier,

    @NotBlank(message = "A senha é obrigatória.")
    String password) {

    public RegisterCustomerAccountCommand from() {
        return new RegisterCustomerAccountCommand(loginIdentifier, password);
    }
}
