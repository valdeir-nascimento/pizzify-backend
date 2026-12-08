package com.pizzify.identity.application.common;

import com.pizzify.identity.domain.aggregate.Account;
import com.pizzify.identity.domain.enums.Role;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AccountResponse(
    UUID id,
    String loginIdentifier,
    List<String> roles,
    String status,
    Instant createdAt,
    Instant updatedAt
) {

    public static AccountResponse from(final Account account) {
        return new AccountResponse(
            account.getId().getValue(),
            account.getLoginIdentifier().value(),
            account.getRoles().stream().map(Role::name).sorted().toList(),
            account.getStatus().name(),
            account.getCreatedAt(),
            account.getUpdatedAt()
        );
    }
}
