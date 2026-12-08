package com.pizzify.kitchen.infrastructure.acl;

import com.pizzify.kitchen.domain.gateway.OrderProgressionGateway;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component("kitchenOrderProgressionAdapter")
@RequiredArgsConstructor
public class OrderProgressionAdapter implements OrderProgressionGateway {

    private static final Logger log = LoggerFactory.getLogger(OrderProgressionAdapter.class);

    private final OrderAdvanceTransaction orderAdvanceTransaction;

    @Override
    public void advanceAfterReady(final UUID orderId) {
        try {
            orderAdvanceTransaction.advance(orderId);
        } catch (final Exception ex) {
            log.warn("Comanda pronta, mas o avanço do pedido {} falhou tecnicamente; sinal ignorado (best-effort).", orderId, ex);
        }
    }
}
