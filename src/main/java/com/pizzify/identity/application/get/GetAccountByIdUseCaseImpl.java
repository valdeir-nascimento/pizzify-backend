package com.pizzify.identity.application.get;

import com.pizzify.identity.application.common.AccountResponse;
import com.pizzify.identity.application.common.IdentityRefusals;
import com.pizzify.identity.domain.aggregate.AccountId;
import com.pizzify.identity.domain.gateway.AccountPersistenceGateway;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetAccountByIdUseCaseImpl implements GetAccountByIdUseCase {

    private final AccountPersistenceGateway persistence;

    @Override
    @Transactional(readOnly = true)
    public Result<AccountResponse> execute(final GetAccountByIdQuery query) {
        return persistence.findById(AccountId.of(query.id()))
            .map(account -> Result.success(AccountResponse.from(account)))
            .orElseGet(() -> Result.failure(IdentityRefusals.accountNotFound()));
    }
}
