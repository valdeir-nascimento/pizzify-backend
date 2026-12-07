package com.pizzify.inventory.domain.gateway;

import java.util.UUID;

/**
 * Porta de ENTRADA (ACL) para validar a existência de um produto do catálogo (004) ao definir a ficha
 * técnica. Contrato estreito e descrito na linguagem do {@code inventory}: só {@code exists}. Implementado em
 * {@code infrastructure.acl} sobre a porta pública {@code ProductLookupFacade}, sem tocar o agregado alheio.
 */
public interface ProductExistenceGateway {

    boolean exists(UUID productId);
}
