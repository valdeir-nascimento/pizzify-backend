package com.pizzify.identity.application.reactivate;

import com.pizzify.identity.application.common.AccountResponse;
import com.pizzify.shared.application.CommandUseCase;

public interface ReactivateAccountUseCase extends CommandUseCase<ReactivateAccountCommand, AccountResponse> {
}
