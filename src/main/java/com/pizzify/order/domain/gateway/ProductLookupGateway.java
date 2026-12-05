package com.pizzify.order.domain.gateway;

import com.pizzify.order.domain.gateway.view.ProductView;

import java.util.Optional;
import java.util.UUID;

/**
 * Porta ACL: resolve um produto por id sem acoplar o domínio ao contexto de Catálogo.
 * Implementada na infraestrutura (sobre {@code ProductFacade}). O domínio só conhece {@link ProductView}.
 */
public interface ProductLookupGateway {
    Optional<ProductView> find(UUID productId);
}
