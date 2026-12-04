package com.pizzify.customer.presentation.customer.request;

import com.pizzify.customer.application.update.UpdateCustomerCommand;

import java.util.UUID;

/**
 * Corpo da atualização do cadastro do cliente. A gestão de endereços deixou de ocorrer aqui (FR-016):
 * o campo {@code addresses} não é mais aceito — use as operações de endereço.
 */
public record UpdateCustomerRequest(
    String name,
    String email,
    String phone
) {

    public UpdateCustomerCommand from(UUID id) {
        return new UpdateCustomerCommand(id, name, email, phone);
    }
}
