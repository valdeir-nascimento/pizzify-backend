package com.pizzify.kitchen.infrastructure.acl;

import com.pizzify.kitchen.domain.gateway.OrderProgressionGateway;
import com.pizzify.order.application.advance.AdvanceOrderStatusCommand;
import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.order.application.facade.OrderFacade;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class OrderProgressionAdapter implements OrderProgressionGateway {

    private static final Logger log = LoggerFactory.getLogger(OrderProgressionAdapter.class);

    private final OrderFacade orderFacade;

    @Override
    public void advanceAfterReady(final UUID orderId) {
        try {
            final Result<OrderResponse> result = orderFacade.advance(new AdvanceOrderStatusCommand(orderId));
            if (result.isFailure()) {
                log.warn("Comanda pronta, mas o avanço do pedido {} foi recusado: {} - {}",
                    orderId, result.error().code(), result.error().message());
            }
        } catch (final Exception ex) {
            log.warn("Comanda pronta, mas o avanço do pedido {} falhou tecnicamente; sinal ignorado (best-effort).",
                orderId, ex);
        }
    }
}
