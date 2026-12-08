package com.pizzify.identity.application.list;

import com.pizzify.identity.application.common.AccountResponse;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.QueryUseCase;

public interface ListAccountsUseCase extends QueryUseCase<ListAccountsQuery, PageResult<AccountResponse>> {
}
