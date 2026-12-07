package com.pizzify.delivery.infrastructure;

import com.pizzify.delivery.domain.event.DeliveryCompletedEvent;
import com.pizzify.delivery.domain.gateway.OrderProgressionGateway;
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
@DisplayName("DeliveryCompletedListener")
class DeliveryCompletedListenerTest {

    @Mock
    OrderProgressionGateway orderProgression;

    @Test
    @DisplayName("Delegates the delivery-completed event to the order-progression gateway")
    void givenDeliveryCompletedEvent_whenHandling_thenAdvancesOrder() {
        DeliveryCompletedListener listener = new DeliveryCompletedListener(orderProgression);
        UUID orderId = UUID.randomUUID();

        listener.onDeliveryCompleted(new DeliveryCompletedEvent(orderId));

        verify(orderProgression).advanceAfterDelivered(orderId);
    }
}
