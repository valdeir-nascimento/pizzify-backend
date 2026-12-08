package com.pizzify.identity.presentation.auth.request;

import com.pizzify.identity.application.authenticate.AuthenticateCommand;

public record LoginRequest(String loginIdentifier, String password) {

    public AuthenticateCommand from() {
        return new AuthenticateCommand(loginIdentifier, password);
    }
}
