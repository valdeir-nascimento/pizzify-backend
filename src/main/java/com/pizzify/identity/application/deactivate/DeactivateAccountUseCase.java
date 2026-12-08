package com.pizzify.identity.application.deactivate;

import com.pizzify.identity.application.common.AccountResponse;
import com.pizzify.shared.application.CommandUseCase;

public interface DeactivateAccountUseCase extends CommandUseCase<DeactivateAccountCommand, AccountResponse> {
}
