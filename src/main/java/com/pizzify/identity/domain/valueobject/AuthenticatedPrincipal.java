package com.pizzify.identity.domain.valueobject;

import com.pizzify.identity.domain.enums.Role;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public record AuthenticatedPrincipal(UUID accountId, String loginIdentifier, Set<Role> roles) {

    public AuthenticatedPrincipal {
        Objects.requireNonNull(accountId, "accountId");
        Objects.requireNonNull(loginIdentifier, "loginIdentifier");
        roles = Set.copyOf(Objects.requireNonNull(roles, "roles"));
    }

    public static AuthenticatedPrincipal of(final UUID accountId, final String loginIdentifier, final Set<Role> roles) {
        return new AuthenticatedPrincipal(accountId, loginIdentifier, roles);
    }
}
