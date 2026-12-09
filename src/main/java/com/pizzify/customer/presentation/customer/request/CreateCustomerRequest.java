package com.pizzify.customer.presentation.customer.request;

import com.pizzify.customer.application.create.CreateCustomerCommand;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateCustomerRequest(
    @NotBlank(message = "O nome é obrigatório.")
    @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres.")
    String name,

    @NotBlank(message = "O e-mail é obrigatório.")
    @Email(message = "E-mail inválido.")
    String email,

    @NotBlank(message = "O telefone é obrigatório.")
    String phone,

    @NotEmpty(message = "Ao menos um endereço de entrega é obrigatório.")
    @Valid
    List<AddressRequest> addresses
) {

    public CreateCustomerCommand from() {
        return new CreateCustomerCommand(name, email, phone, AddressRequest.from(addresses));
    }
}
