package com.pizzify.identity.application.common;

import com.pizzify.identity.domain.enums.Role;
import com.pizzify.identity.domain.valueobject.SessionToken;

import java.time.Instant;
import java.util.List;
import java.util.Set;

public record AuthenticationResponse(
    String accessToken,
    String tokenType,
    Instant expiresAt,
    List<String> roles
) {

    public static AuthenticationResponse from(final SessionToken token, final Set<Role> roles) {
        return new AuthenticationResponse(
            token.value(),
            "Bearer",
            token.expiresAt(),
            roles.stream().map(Role::name).sorted().toList()
        );
    }
}
