package com.pizzify.kitchen.domain.gateway;

import java.util.UUID;

/**
 * Porta ACL (saída): sinaliza que a comanda ficou pronta, pedindo o avanço do pedido pela fronteira.
 *
 * <p>Best-effort por contrato (KIT-SIG-001): a implementação nunca lança — uma falha ao avançar o
 * pedido é registrada em log e absorvida, pois a cozinha é a fonte da verdade do preparo e o estado
 * {@code READY} da comanda não pode ser revertido por uma falha do contexto {@code order}.
 */
public interface OrderProgressionGateway {

    void advanceAfterReady(UUID orderId);
}
