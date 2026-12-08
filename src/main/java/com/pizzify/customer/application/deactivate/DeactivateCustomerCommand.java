package com.pizzify.customer.application.deactivate;

import com.pizzify.shared.application.Command;

import java.util.UUID;

public record DeactivateCustomerCommand(UUID id) implements Command<Void> {
}
