package com.pizzify.identity.application.get;

import com.pizzify.identity.application.common.AccountResponse;
import com.pizzify.shared.application.QueryUseCase;

public interface GetAccountByIdUseCase extends QueryUseCase<GetAccountByIdQuery, AccountResponse> {
}
