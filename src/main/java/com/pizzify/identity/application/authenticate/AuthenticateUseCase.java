package com.pizzify.identity.application.authenticate;

import com.pizzify.identity.application.common.AuthenticationResponse;
import com.pizzify.shared.application.CommandUseCase;

public interface AuthenticateUseCase extends CommandUseCase<AuthenticateCommand, AuthenticationResponse> {
}
