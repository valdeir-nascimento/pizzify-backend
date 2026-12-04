package com.pizzify.customer.domain.service;

import com.pizzify.customer.domain.aggregate.CustomerId;
import com.pizzify.customer.domain.enums.CustomerErrorCodes;
import com.pizzify.customer.domain.gateway.CustomerUniquenessGateway;
import com.pizzify.customer.domain.valueobject.Email;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

public class CustomerUniquenessService {

    private static final String FIELD = "email";

    private final CustomerUniquenessGateway uniquenessGateway;

    public CustomerUniquenessService(final CustomerUniquenessGateway uniquenessGateway) {
        this.uniquenessGateway = uniquenessGateway;
    }

    /**
     * Garante que o e-mail não está em uso por um cliente ativo (cadastro).
     *
     * @throws DomainException quando já existe um cliente ativo com o e-mail
     */
    public void ensureAvailable(final Email email) {
        if (uniquenessGateway.existsActiveByEmail(email)) {
            throw DomainException.with(ErrorMessage.of(CustomerErrorCodes.EMAIL_DUPLICATED, "E-mail já está em uso por um cliente ativo.", FIELD));
        }
    }

    /**
     * Garante que o e-mail não está em uso por OUTRO cliente ativo (atualização).
     *
     * @throws DomainException quando outro cliente ativo já usa o e-mail
     */
    public void ensureAvailableForOther(final Email email, final CustomerId current) {
        if (uniquenessGateway.existsActiveByEmailExcluding(email, current)) {
            throw DomainException.with(ErrorMessage.of(CustomerErrorCodes.EMAIL_DUPLICATED, "E-mail já está em uso por outro cliente ativo.", FIELD));
        }
    }
}
