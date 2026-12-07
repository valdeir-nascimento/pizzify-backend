package com.pizzify.notification.domain.gateway;

import com.pizzify.notification.domain.gateway.view.CustomerContact;

import java.util.Optional;
import java.util.UUID;

/**
 * Porta ACL de leitura do cliente (contexto {@code customer}, 001). Implementada na infraestrutura
 * ({@code CustomerLookupAdapter} → {@code CustomerLookupFacade.getById}); o domínio do {@code notification}
 * não conhece tipos do {@code customer}. Vazio quando o cliente não existe (NOT-INTEG-002).
 */
public interface CustomerLookupGateway {

    Optional<CustomerContact> find(UUID customerId);
}
