package com.pizzify.inventory.domain.gateway;

import com.pizzify.inventory.domain.gateway.view.OrderItemsView;

import java.util.Optional;
import java.util.UUID;

/**
 * Porta de ENTRADA (ACL) que lê os itens de um pedido do order (005) para a baixa de insumos. Contrato
 * estreito na linguagem do {@code inventory}; implementado em {@code infrastructure.acl} sobre a porta pública
 * {@code OrderLookupFacade}, sem tocar o agregado alheio. {@code Optional.empty()} quando o pedido não existe.
 */
public interface OrderItemsGateway {

    Optional<OrderItemsView> find(UUID orderId);
}
