package com.pizzify.identity.domain.gateway;

import com.pizzify.identity.domain.aggregate.Account;
import com.pizzify.identity.domain.enums.AccountStatus;
import com.pizzify.identity.domain.enums.Role;

import java.util.List;

public interface AccountQueryGateway {

    /**
     * Lista contas com filtros opcionais (nulos = sem filtro) por papel e status, paginadas.
     */
    List<Account> findAll(Role role, AccountStatus status, int page, int size);

    long count(Role role, AccountStatus status);
}
