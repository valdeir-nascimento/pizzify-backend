package com.pizzify.identity.application.list;

import com.pizzify.identity.application.common.AccountResponse;
import com.pizzify.identity.domain.enums.AccountStatus;
import com.pizzify.identity.domain.enums.Role;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Query;

public record ListAccountsQuery(int page, int size, Role role, AccountStatus status)
    implements Query<PageResult<AccountResponse>> {
}
