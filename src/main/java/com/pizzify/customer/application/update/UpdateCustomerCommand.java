package com.pizzify.customer.application.update;

import com.pizzify.customer.application.common.CustomerResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

/**
 * Command de atualização do cadastro do cliente. A gestão de endereços deixou de pertencer a este
 * fluxo (FR-016) e passou a ser feita pelas operações de endereço.
 */
public record UpdateCustomerCommand(
    UUID id,
    String name,
    String email,
    String phone) implements Command<CustomerResponse> {
}
