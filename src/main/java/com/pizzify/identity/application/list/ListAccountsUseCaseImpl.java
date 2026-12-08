package com.pizzify.identity.application.list;

import com.pizzify.identity.application.common.AccountResponse;
import com.pizzify.identity.domain.aggregate.Account;
import com.pizzify.identity.domain.gateway.AccountQueryGateway;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListAccountsUseCaseImpl implements ListAccountsUseCase {

    private final AccountQueryGateway accountQuery;

    @Override
    @Transactional(readOnly = true)
    public Result<PageResult<AccountResponse>> execute(final ListAccountsQuery query) {
        final int page = Math.max(query.page(), 0);
        final int size = query.size() <= 0 ? 20 : Math.min(query.size(), 100);

        final List<Account> accounts = accountQuery.findAll(query.role(), query.status(), page, size);
        final long total = accountQuery.count(query.role(), query.status());
        final List<AccountResponse> content = accounts.stream().map(AccountResponse::from).toList();

        return Result.success(PageResult.of(content, page, size, total));
    }
}
