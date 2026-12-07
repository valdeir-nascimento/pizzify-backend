package com.pizzify.kitchen.infrastructure;

import com.pizzify.kitchen.domain.event.KitchenTicketReadyEvent;
import com.pizzify.kitchen.domain.gateway.OrderProgressionGateway;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.Mockito.verify;

/**
 * O listener (AFTER_COMMIT) apenas repassa o id do pedido para a porta de avanço. A semântica best-effort
 * (absorver falhas) é provada por {@code OrderProgressionAdapterTest}; aqui garantimos a delegação.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("KitchenTicketReadyListener")
class KitchenTicketReadyListenerTest {

    @Mock
    OrderProgressionGateway orderProgression;

    @Test
    @DisplayName("Delegates the ready event to the order-progression gateway")
    void givenReadyEvent_whenHandling_thenAdvancesOrder() {
        KitchenTicketReadyListener listener = new KitchenTicketReadyListener(orderProgression);
        UUID orderId = UUID.randomUUID();

        listener.onTicketReady(new KitchenTicketReadyEvent(orderId));

        verify(orderProgression).advanceAfterReady(orderId);
    }
}
