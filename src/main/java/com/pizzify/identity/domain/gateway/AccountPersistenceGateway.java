package com.pizzify.identity.domain.gateway;

import com.pizzify.identity.domain.aggregate.Account;
import com.pizzify.identity.domain.aggregate.AccountId;
import com.pizzify.identity.domain.enums.Role;
import com.pizzify.identity.domain.valueobject.LoginIdentifier;

import java.util.Optional;

public interface AccountPersistenceGateway {

    Account save(Account account);

    Optional<Account> findById(AccountId id);

    Optional<Account> findByLoginIdentifier(LoginIdentifier loginIdentifier);

    boolean existsByLoginIdentifier(LoginIdentifier loginIdentifier);

    boolean existsByRole(Role role);
}
