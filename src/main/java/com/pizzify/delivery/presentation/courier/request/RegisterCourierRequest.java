package com.pizzify.delivery.presentation.courier.request;

import com.pizzify.delivery.application.courier.register.RegisterCourierCommand;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterCourierRequest(
    @NotBlank(message = "O nome do entregador é obrigatório.")
    @Size(max = 150, message = "O nome do entregador deve ter no máximo 150 caracteres.")
    String name,

    @NotBlank(message = "O telefone é obrigatório.")
    String phone
) {
    public RegisterCourierCommand from() {
        return new RegisterCourierCommand(name, phone);
    }
}
