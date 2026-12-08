package com.pizzify.identity.presentation.account.request;

import com.pizzify.identity.application.provision.ProvisionAccountCommand;

import java.util.List;

public record ProvisionAccountRequest(String loginIdentifier, String password, List<String> roles) {

    public ProvisionAccountCommand from() {
        return new ProvisionAccountCommand(loginIdentifier, password, roles);
    }
}
