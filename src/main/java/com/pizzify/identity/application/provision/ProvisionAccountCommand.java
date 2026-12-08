package com.pizzify.identity.application.provision;

import com.pizzify.identity.application.common.AccountResponse;
import com.pizzify.shared.application.Command;

import java.util.List;

/**
 * Provisionamento de conta de equipe/admin (somente ADMIN). Os papéis chegam como texto e são resolvidos
 * para o enum {@code Role} no caso de uso (papel inválido/ausente → recusa de validação).
 */
public record ProvisionAccountCommand(String loginIdentifier, String password, List<String> roles)
    implements Command<AccountResponse> {
}
