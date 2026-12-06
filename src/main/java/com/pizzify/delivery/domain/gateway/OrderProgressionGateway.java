package com.pizzify.delivery.domain.gateway;

import java.util.UUID;

/**
 * Porta ACL de saída: sinaliza o avanço do pedido após a entrega ser concluída. Implementada na
 * infraestrutura sobre a porta pública do {@code order}, em best-effort — uma falha não reverte o
 * {@code DELIVERED} da entrega (DEL-SIG-001).
 */
public interface OrderProgressionGateway {
    void advanceAfterDelivered(UUID orderId);
}
