package com.pizzify.identity.application.facade;

import com.pizzify.identity.application.authenticate.AuthenticateCommand;
import com.pizzify.identity.application.common.AccountResponse;
import com.pizzify.identity.application.common.AuthenticationResponse;
import com.pizzify.identity.application.deactivate.DeactivateAccountCommand;
import com.pizzify.identity.application.get.GetAccountByIdQuery;
import com.pizzify.identity.application.list.ListAccountsQuery;
import com.pizzify.identity.application.provision.ProvisionAccountCommand;
import com.pizzify.identity.application.reactivate.ReactivateAccountCommand;
import com.pizzify.identity.application.register.RegisterCustomerAccountCommand;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;

/**
 * Porta pública do bounded context {@code identity} (013): criar/provisionar contas, autenticar, consultar,
 * listar e desativar/reativar. Consumida apenas pela apresentação — nenhum outro contexto consome o
 * {@code identity} (ele é independente, sem ACL de entrada nem de saída cross-context).
 */
public interface IdentityFacade {

    Result<AccountResponse> register(RegisterCustomerAccountCommand command);

    Result<AccountResponse> provision(ProvisionAccountCommand command);

    Result<AuthenticationResponse> authenticate(AuthenticateCommand command);

    Result<AccountResponse> getById(GetAccountByIdQuery query);

    Result<PageResult<AccountResponse>> list(ListAccountsQuery query);

    Result<AccountResponse> deactivate(DeactivateAccountCommand command);

    Result<AccountResponse> reactivate(ReactivateAccountCommand command);
}
