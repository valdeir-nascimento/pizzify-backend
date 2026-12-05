package com.pizzify.kitchen.domain;

import com.pizzify.kitchen.domain.aggregate.TicketItem;
import com.pizzify.kitchen.domain.gateway.view.OrderLineView;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("TicketItem entity")
class TicketItemTest {

    @Test
    @DisplayName("Exposes productId, productName (snapshot) and quantity")
    void givenProductData_whenCreating_thenExposesFields() {
        UUID productId = UUID.randomUUID();

        TicketItem item = TicketItem.of(productId, "Margherita", 3);

        assertThat(item.getId()).isNotNull();
        assertThat(item.getProductId()).isEqualTo(productId);
        assertThat(item.getProductName()).isEqualTo("Margherita");
        assertThat(item.getQuantity()).isEqualTo(3);
    }

    @Test
    @DisplayName("Is built from an OrderLineView carried by the ACL, copying the snapshot")
    void givenOrderLineView_whenMapping_thenCopiesSnapshot() {
        OrderLineView line = new OrderLineView(UUID.randomUUID(), "Calabresa", 2);

        TicketItem item = TicketItem.of(line.productId(), line.productName(), line.quantity());

        assertThat(item.getProductId()).isEqualTo(line.productId());
        assertThat(item.getProductName()).isEqualTo("Calabresa");
        assertThat(item.getQuantity()).isEqualTo(2);
    }

    @Test
    @DisplayName("Is immutable: exposes no setter methods")
    void givenEntity_whenInspectingApi_thenNoSetters() {
        boolean hasSetter = Arrays.stream(TicketItem.class.getMethods())
            .anyMatch(method -> method.getName().startsWith("set"));

        assertThat(hasSetter).isFalse();
    }
}
