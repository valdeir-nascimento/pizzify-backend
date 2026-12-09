package com.pizzify.customer.presentation.customer.request;

import com.pizzify.customer.application.update.UpdateCustomerCommand;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * Corpo da atualização do cadastro do cliente. A gestão de endereços deixou de ocorrer aqui (FR-016):
 * o campo {@code addresses} não é mais aceito — use as operações de endereço.
 */
public record UpdateCustomerRequest(
    @NotBlank(message = "O nome é obrigatório.")
    @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres.")
    String name,

    @NotBlank(message = "O e-mail é obrigatório.")
    @Email(message = "E-mail inválido.")
    String email,

    @NotBlank(message = "O telefone é obrigatório.")
    String phone
) {

    public UpdateCustomerCommand from(UUID id) {
        return new UpdateCustomerCommand(id, name, email, phone);
    }
}
