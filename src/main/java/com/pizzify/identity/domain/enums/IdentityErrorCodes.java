package com.pizzify.identity.domain.enums;

import com.pizzify.shared.domain.ErrorCode;

/**
 * Códigos estáveis das recusas do contexto {@code identity}. O consumidor distingue a regra pelo
 * {@code code}; a mensagem é o texto em português e pode mudar sem aviso.
 */
public enum IdentityErrorCodes implements ErrorCode {

    LOGIN_IDENTIFIER_REQUIRED("identity.loginIdentifier.required"),
    LOGIN_IDENTIFIER_INVALID("identity.loginIdentifier.invalid"),
    LOGIN_IDENTIFIER_DUPLICATE("identity.loginIdentifier.duplicate"),
    PASSWORD_REQUIRED("identity.password.required"),
    PASSWORD_WEAK("identity.password.weak"),
    ROLE_REQUIRED("identity.role.required"),
    ROLE_INVALID("identity.role.invalid"),
    CREDENTIALS_INVALID("identity.credentials.invalid"),
    ACCOUNT_NOT_FOUND("identity.account.notFound"),
    ACCOUNT_STATUS_INVALID_TRANSITION("identity.account.status.invalidTransition"),
    VALIDATION_FAILED("identity.validation_failed");

    private final String code;

    IdentityErrorCodes(final String code) {
        this.code = code;
    }

    @Override
    public String code() {
        return code;
    }
}
