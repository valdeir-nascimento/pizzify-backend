package com.pizzify.delivery.infrastructure.acl;

import com.pizzify.order.application.advance.AdvanceOrderStatusCommand;
import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.order.application.facade.OrderProgressionFacade;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component("deliveryOrderAdvanceTransaction")
@RequiredArgsConstructor
public class OrderAdvanceTransaction {

    private static final Logger log = LoggerFactory.getLogger(OrderAdvanceTransaction.class);

    private final OrderProgressionFacade orderProgression;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void advance(final UUID orderId) {
        final Result<OrderResponse> result = orderProgression.advance(new AdvanceOrderStatusCommand(orderId));
        if (result.isFailure()) {
            log.warn("Entrega concluída, mas o avanço do pedido {} foi recusado: {} - {}",
                orderId, result.error().code(), result.error().message());
        }
    }
}
