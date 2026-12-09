package com.pizzify.identity.presentation.account.request;

import com.pizzify.identity.application.provision.ProvisionAccountCommand;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record ProvisionAccountRequest(
    @NotBlank(message = "O identificador de login é obrigatório.")
    String loginIdentifier,

    @NotBlank(message = "A senha é obrigatória.")
    String password,

    @NotEmpty(message = "Ao menos um perfil é obrigatório.")
    List<String> roles) {

    public ProvisionAccountCommand from() {
        return new ProvisionAccountCommand(loginIdentifier, password, roles);
    }
}
