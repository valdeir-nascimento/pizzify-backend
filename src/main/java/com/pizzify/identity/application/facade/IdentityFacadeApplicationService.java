package com.pizzify.identity.application.facade;

import com.pizzify.identity.application.authenticate.AuthenticateCommand;
import com.pizzify.identity.application.authenticate.AuthenticateUseCase;
import com.pizzify.identity.application.common.AccountResponse;
import com.pizzify.identity.application.common.AuthenticationResponse;
import com.pizzify.identity.application.deactivate.DeactivateAccountCommand;
import com.pizzify.identity.application.deactivate.DeactivateAccountUseCase;
import com.pizzify.identity.application.get.GetAccountByIdQuery;
import com.pizzify.identity.application.get.GetAccountByIdUseCase;
import com.pizzify.identity.application.list.ListAccountsQuery;
import com.pizzify.identity.application.list.ListAccountsUseCase;
import com.pizzify.identity.application.provision.ProvisionAccountCommand;
import com.pizzify.identity.application.provision.ProvisionAccountUseCase;
import com.pizzify.identity.application.reactivate.ReactivateAccountCommand;
import com.pizzify.identity.application.reactivate.ReactivateAccountUseCase;
import com.pizzify.identity.application.register.RegisterCustomerAccountCommand;
import com.pizzify.identity.application.register.RegisterCustomerAccountUseCase;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class IdentityFacadeApplicationService implements IdentityFacade {

    private final RegisterCustomerAccountUseCase registerCustomerAccountUseCase;
    private final ProvisionAccountUseCase provisionAccountUseCase;
    private final AuthenticateUseCase authenticateUseCase;
    private final GetAccountByIdUseCase getAccountByIdUseCase;
    private final ListAccountsUseCase listAccountsUseCase;
    private final DeactivateAccountUseCase deactivateAccountUseCase;
    private final ReactivateAccountUseCase reactivateAccountUseCase;

    @Override
    public Result<AccountResponse> register(final RegisterCustomerAccountCommand command) {
        return registerCustomerAccountUseCase.execute(command);
    }

    @Override
    public Result<AccountResponse> provision(final ProvisionAccountCommand command) {
        return provisionAccountUseCase.execute(command);
    }

    @Override
    public Result<AuthenticationResponse> authenticate(final AuthenticateCommand command) {
        return authenticateUseCase.execute(command);
    }

    @Override
    public Result<AccountResponse> getById(final GetAccountByIdQuery query) {
        return getAccountByIdUseCase.execute(query);
    }

    @Override
    public Result<PageResult<AccountResponse>> list(final ListAccountsQuery query) {
        return listAccountsUseCase.execute(query);
    }

    @Override
    public Result<AccountResponse> deactivate(final DeactivateAccountCommand command) {
        return deactivateAccountUseCase.execute(command);
    }

    @Override
    public Result<AccountResponse> reactivate(final ReactivateAccountCommand command) {
        return reactivateAccountUseCase.execute(command);
    }
}
