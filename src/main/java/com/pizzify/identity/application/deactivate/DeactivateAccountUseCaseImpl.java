package com.pizzify.identity.application.deactivate;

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
 * Desativa uma conta: {@code ACTIVE → INACTIVE}. Não encontrada → 404; transição inválida (já inativa) →
 * 422. Sem {@code try/catch} de fluxo.
 */
@Service
@RequiredArgsConstructor
public class DeactivateAccountUseCaseImpl implements DeactivateAccountUseCase {

    private final AccountPersistenceGateway persistence;

    @Override
    @Transactional
    public Result<AccountResponse> execute(final DeactivateAccountCommand command) {
        return persistence.findById(AccountId.of(command.id()))
            .map(this::deactivate)
            .orElseGet(() -> Result.failure(IdentityRefusals.accountNotFound()));
    }

    private Result<AccountResponse> deactivate(final Account account) {
        final Notification notification = Notification.create();
        notification.validate(() -> {
            account.deactivate();
            return account;
        });
        if (notification.hasErrors()) {
            return Result.failure(IdentityRefusals.from(notification));
        }
        persistence.save(account);
        return Result.success(AccountResponse.from(account));
    }
}
