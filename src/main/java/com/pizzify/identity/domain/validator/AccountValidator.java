package com.pizzify.identity.domain.validator;

import com.pizzify.identity.domain.aggregate.Account;
import com.pizzify.identity.domain.enums.IdentityErrorCodes;
import com.pizzify.shared.domain.validation.ValidationHandler;
import com.pizzify.shared.domain.validation.Validator;

/**
 * Regras de campo do agregado {@link Account}: identificador de login e credencial presentes, e
 * <b>ao menos um papel</b>. O formato do e-mail e a não-branquice do hash já são garantidos pelos VOs
 * {@code LoginIdentifier}/{@code PasswordCredential}; a unicidade do login é serviço de domínio.
 */
public class AccountValidator extends Validator {

    private final Account account;

    public AccountValidator(final Account account, final ValidationHandler handler) {
        super(handler);
        this.account = account;
    }

    @Override
    public void validate() {
        addErrorIf(
            account.getLoginIdentifier() == null,
            IdentityErrorCodes.LOGIN_IDENTIFIER_REQUIRED,
            "O identificador de login é obrigatório.",
            "loginIdentifier"
        );
        addErrorIf(
            account.getCredential() == null,
            IdentityErrorCodes.PASSWORD_REQUIRED,
            "A credencial de senha é obrigatória.",
            "password"
        );
        addErrorIf(
            account.getRoles() == null || account.getRoles().isEmpty(),
            IdentityErrorCodes.ROLE_REQUIRED,
            "A conta deve ter ao menos um papel.",
            "roles"
        );
    }
}
