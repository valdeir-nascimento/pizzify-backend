package com.pizzify.identity.application.authenticate;

import com.pizzify.identity.application.common.AuthenticationResponse;
import com.pizzify.shared.application.Command;

/**
 * Autenticação: identificador de login + senha. Produz uma credencial de sessão ({@code AuthenticationResponse}).
 */
public record AuthenticateCommand(String loginIdentifier, String password)
    implements Command<AuthenticationResponse> {
}
