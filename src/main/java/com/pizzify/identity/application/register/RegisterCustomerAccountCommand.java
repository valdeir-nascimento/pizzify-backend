package com.pizzify.identity.application.register;

import com.pizzify.identity.application.common.AccountResponse;
import com.pizzify.shared.application.Command;

public record RegisterCustomerAccountCommand(String loginIdentifier, String password)
    implements Command<AccountResponse> {
}
