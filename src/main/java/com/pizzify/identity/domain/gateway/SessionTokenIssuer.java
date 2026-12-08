package com.pizzify.identity.domain.gateway;

import com.pizzify.identity.domain.valueobject.AuthenticatedPrincipal;
import com.pizzify.identity.domain.valueobject.SessionToken;

/**
 * Porta de saída de emissão da credencial de sessão. O domínio conhece apenas esta interface; a
 * implementação (JWT HMAC via Nimbus, na infraestrutura) é detalhe substituível.
 */
public interface SessionTokenIssuer {

    SessionToken issue(AuthenticatedPrincipal principal);
}
