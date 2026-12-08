package com.pizzify.identity.application.reactivate;

import com.pizzify.identity.application.common.AccountResponse;
import com.pizzify.identity.application.common.IdentityRefusals;
import com.pizzify.identity.domain.aggregate.Account;
import com.pizzify.identity.domain.aggregate.AccountId;
import com.pizzify.identity.domain.gateway.AccountPersistenceGateway;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reativa uma conta: {@code INACTIVE → ACTIVE}. Não encontrada → 404; transição inválida (já ativa) →
 * 422. Sem {@code try/catch} de fluxo.
 */
@Service
@RequiredArgsConstructor
public class ReactivateAccountUseCaseImpl implements ReactivateAccountUseCase {

    private final AccountPersistenceGateway persistence;

    @Override
    @Transactional
    public Result<AccountResponse> execute(final ReactivateAccountCommand command) {
        return persistence.findById(AccountId.of(command.id()))
            .map(this::reactivate)
            .orElseGet(() -> Result.failure(IdentityRefusals.accountNotFound()));
    }

    private Result<AccountResponse> reactivate(final Account account) {
        final Notification notification = Notification.create();
        notification.validate(() -> {
            account.reactivate();
            return account;
        });
        if (notification.hasErrors()) {
            return Result.failure(IdentityRefusals.from(notification));
        }
        persistence.save(account);
        return Result.success(AccountResponse.from(account));
    }
}
