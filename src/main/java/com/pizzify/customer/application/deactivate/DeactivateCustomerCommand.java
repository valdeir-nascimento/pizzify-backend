package com.pizzify.customer.application.deactivate;

import com.pizzify.shared.application.Command;

import java.util.UUID;

/**
 * Command de desativação (remoção lógica) de cliente.
 */
public record DeactivateCustomerCommand(UUID id) implements Command<Void> {
}
