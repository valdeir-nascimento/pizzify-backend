package com.pizzify.notification.domain;

import com.pizzify.notification.domain.enums.NotificationEvent;
import com.pizzify.notification.domain.gateway.view.OrderRef;
import com.pizzify.notification.domain.service.NotificationMessageFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("NotificationMessageFactory")
class NotificationMessageFactoryTest {

    private final NotificationMessageFactory factory = new NotificationMessageFactory();

    @ParameterizedTest
    @EnumSource(NotificationEvent.class)
    @DisplayName("Builds a non-blank content referencing the order for every event")
    void givenEvent_whenBuilding_thenNonBlankReferencingOrder(final NotificationEvent event) {
        UUID orderId = UUID.randomUUID();

        String content = factory.build(event, new OrderRef(orderId, UUID.randomUUID()));

        assertThat(content).isNotBlank();
        assertThat(content).contains(orderId.toString());
    }

    @Test
    @DisplayName("Produces distinct content per event")
    void givenDifferentEvents_whenBuilding_thenDistinctContent() {
        OrderRef order = new OrderRef(UUID.randomUUID(), UUID.randomUUID());

        String confirmed = factory.build(NotificationEvent.ORDER_CONFIRMED, order);
        String delivered = factory.build(NotificationEvent.ORDER_DELIVERED, order);
        String cancelled = factory.build(NotificationEvent.ORDER_CANCELLED, order);

        assertThat(confirmed).isNotEqualTo(delivered);
        assertThat(delivered).isNotEqualTo(cancelled);
        assertThat(confirmed).isNotEqualTo(cancelled);
    }
}
