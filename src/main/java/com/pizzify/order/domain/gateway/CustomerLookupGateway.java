package com.pizzify.order.domain.gateway;

import com.pizzify.order.domain.gateway.view.CustomerView;

import java.util.Optional;
import java.util.UUID;

/**
 * Porta ACL: resolve um cliente por id sem acoplar o domínio ao contexto de Clientes.
 * Implementada na infraestrutura (sobre {@code CustomerFacade}). O domínio só conhece {@link CustomerView}.
 */
public interface CustomerLookupGateway {

    Optional<CustomerView> find(UUID customerId);
}
