package com.pizzify.delivery.infrastructure.acl;

import com.pizzify.delivery.domain.gateway.OrderProgressionGateway;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * ACL de saída do {@code delivery}: emite o sinal de avanço do pedido pela porta pública do {@code order},
 * em best-effort. Uma falha — recusa de negócio ou exceção técnica — é absorvida e não reverte o
 * {@code DELIVERED} já persistido (a entrega é a verdade da logística — DEL-SIG-001 / FR-020).
 */
@Component("deliveryOrderProgressionAdapter")
@RequiredArgsConstructor
public class OrderProgressionAdapter implements OrderProgressionGateway {

    private static final Logger log = LoggerFactory.getLogger(OrderProgressionAdapter.class);

    private final OrderAdvanceTransaction orderAdvanceTransaction;

    @Override
    public void advanceAfterDelivered(final UUID orderId) {
        try {
            orderAdvanceTransaction.advance(orderId);
        } catch (final Exception ex) {
            log.warn("Entrega concluída, mas o avanço do pedido {} falhou tecnicamente; sinal ignorado (best-effort).", orderId, ex);
        }
    }
}
