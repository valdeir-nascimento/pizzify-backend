package com.pizzify.identity.application.provision;

import com.pizzify.identity.application.common.AccountResponse;
import com.pizzify.shared.application.CommandUseCase;

public interface ProvisionAccountUseCase extends CommandUseCase<ProvisionAccountCommand, AccountResponse> {
}
