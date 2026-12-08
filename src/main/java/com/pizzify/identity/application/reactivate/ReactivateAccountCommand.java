package com.pizzify.identity.application.reactivate;

import com.pizzify.identity.application.common.AccountResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record ReactivateAccountCommand(UUID id) implements Command<AccountResponse> {
}
