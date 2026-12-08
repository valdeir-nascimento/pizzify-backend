package com.pizzify.identity.application.deactivate;

import com.pizzify.identity.application.common.AccountResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record DeactivateAccountCommand(UUID id) implements Command<AccountResponse> {
}
