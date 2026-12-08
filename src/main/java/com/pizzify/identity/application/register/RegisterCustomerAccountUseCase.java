package com.pizzify.identity.application.register;

import com.pizzify.identity.application.common.AccountResponse;
import com.pizzify.shared.application.CommandUseCase;

public interface RegisterCustomerAccountUseCase extends CommandUseCase<RegisterCustomerAccountCommand, AccountResponse> {
}
