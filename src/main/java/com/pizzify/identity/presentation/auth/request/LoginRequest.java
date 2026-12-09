package com.pizzify.identity.presentation.auth.request;

import com.pizzify.identity.application.authenticate.AuthenticateCommand;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
    @NotBlank(message = "O identificador de login é obrigatório.")
    String loginIdentifier,

    @NotBlank(message = "A senha é obrigatória.")
    String password) {

    public AuthenticateCommand from() {
        return new AuthenticateCommand(loginIdentifier, password);
    }
}
