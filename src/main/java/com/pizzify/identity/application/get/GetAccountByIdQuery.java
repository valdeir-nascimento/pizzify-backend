package com.pizzify.identity.application.get;

import com.pizzify.identity.application.common.AccountResponse;
import com.pizzify.shared.application.Query;

import java.util.UUID;

public record GetAccountByIdQuery(UUID id) implements Query<AccountResponse> {
}
