package com.pizzify.order.domain;

import com.pizzify.order.domain.aggregate.CustomerContact;
import com.pizzify.order.domain.aggregate.Order;
import com.pizzify.order.domain.aggregate.OrderItemDraft;
import com.pizzify.order.domain.enums.DeliveryType;
import com.pizzify.order.domain.enums.OrderErrorCodes;
import com.pizzify.order.domain.enums.OrderStatus;
import com.pizzify.order.domain.valueobject.DeliveryAddressSnapshot;
import com.pizzify.order.domain.valueobject.Money;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Order aggregate")
class OrderTest {

    private static final CustomerContact CONTACT = new CustomerContact("Maria Souza", "+55 11 99999-0000");

    private static DeliveryAddressSnapshot address() {
        return DeliveryAddressSnapshot.reconstitute(
            "Rua das Pizzas", "100", null, "Centro", "Sao Paulo", "SP", "01001-000");
    }

    private static OrderItemDraft draft(final UUID productId, final int quantity) {
        return new OrderItemDraft(productId, "Margherita", Money.ofTrusted(new BigDecimal("39.90")), quantity);
    }

    @Test
    @DisplayName("Places a delivery order born RECEIVED with the computed total")
    void givenValidDelivery_whenPlacing_thenReceivedWithTotal() {
        Order order = Order.place(UUID.randomUUID(), CONTACT, DeliveryType.DELIVERY, address(),
            List.of(draft(UUID.randomUUID(), 2)));

        assertThat(order.getStatus()).isEqualTo(OrderStatus.RECEIVED);
        assertThat(order.isNew()).isTrue();
        assertThat(order.getItems()).hasSize(1);
        assertThat(order.getTotal().amount()).isEqualByComparingTo("79.80");
    }

    @Test
    @DisplayName("Consolidates repeated products into a single item summing quantities")
    void givenRepeatedProduct_whenPlacing_thenConsolidatesItem() {
        UUID productId = UUID.randomUUID();

        Order order = Order.place(UUID.randomUUID(), CONTACT, DeliveryType.DELIVERY, address(),
            List.of(draft(productId, 2), draft(productId, 3)));

        assertThat(order.getItems()).hasSize(1);
        assertThat(order.getItems().getFirst().getQuantity()).isEqualTo(5);
        assertThat(order.getTotal().amount()).isEqualByComparingTo("199.50");
    }

    @Test
    @DisplayName("Rejects an order with no items")
    void givenNoItems_whenPlacing_thenThrowItemsRequired() {
        assertThatThrownBy(() -> Order.place(UUID.randomUUID(), CONTACT, DeliveryType.DELIVERY, address(), List.of()))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(OrderErrorCodes.ORDER_ITEMS_REQUIRED));
    }

    @Test
    @DisplayName("Rejects an item quantity below 1")
    void givenZeroQuantity_whenPlacing_thenThrowQuantityInvalid() {
        assertThatThrownBy(() -> Order.place(UUID.randomUUID(), CONTACT, DeliveryType.DELIVERY, address(),
            List.of(draft(UUID.randomUUID(), 0))))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(OrderErrorCodes.ORDER_ITEM_QUANTITY_INVALID));
    }

    @Test
    @DisplayName("Rejects a delivery order without an address")
    void givenDeliveryWithoutAddress_whenPlacing_thenThrowAddressRequired() {
        assertThatThrownBy(() -> Order.place(UUID.randomUUID(), CONTACT, DeliveryType.DELIVERY, null,
            List.of(draft(UUID.randomUUID(), 1))))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(OrderErrorCodes.ORDER_ADDRESS_REQUIRED));
    }

    @Test
    @DisplayName("Rejects a pickup order carrying an address")
    void givenPickupWithAddress_whenPlacing_thenThrowAddressNotAllowed() {
        assertThatThrownBy(() -> Order.place(UUID.randomUUID(), CONTACT, DeliveryType.PICKUP, address(),
            List.of(draft(UUID.randomUUID(), 1))))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(OrderErrorCodes.ORDER_ADDRESS_NOT_ALLOWED));
    }

    @Test
    @DisplayName("Accumulates every structural violation in a single refusal")
    void givenMultipleInvalid_whenPlacing_thenAccumulateAllErrors() {
        assertThatThrownBy(() -> Order.place(UUID.randomUUID(), CONTACT, DeliveryType.DELIVERY, null,
            List.of(draft(UUID.randomUUID(), 0))))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(OrderErrorCodes.ORDER_ITEM_QUANTITY_INVALID, OrderErrorCodes.ORDER_ADDRESS_REQUIRED));
    }

    @Test
    @DisplayName("Advances a delivery order along its lifecycle path to DELIVERED")
    void givenDeliveryOrder_whenAdvancing_thenFollowsDeliveryPath() {
        Order order = Order.place(UUID.randomUUID(), CONTACT, DeliveryType.DELIVERY, address(),
            List.of(draft(UUID.randomUUID(), 1)));

        order.advance();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PREPARING);
        order.advance();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.OUT_FOR_DELIVERY);
        order.advance();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.DELIVERED);
    }

    @Test
    @DisplayName("Advances a pickup order through READY_FOR_PICKUP to DELIVERED")
    void givenPickupOrder_whenAdvancing_thenFollowsPickupPath() {
        Order order = Order.place(UUID.randomUUID(), CONTACT, DeliveryType.PICKUP, null,
            List.of(draft(UUID.randomUUID(), 1)));

        order.advance();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PREPARING);
        order.advance();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.READY_FOR_PICKUP);
        order.advance();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.DELIVERED);
    }

    @Test
    @DisplayName("Rejects advancing an order already in a terminal state")
    void givenDeliveredOrder_whenAdvancing_thenThrowTransitionInvalid() {
        Order order = Order.place(UUID.randomUUID(), CONTACT, DeliveryType.PICKUP, null,
            List.of(draft(UUID.randomUUID(), 1)));
        order.advance();
        order.advance();
        order.advance();

        assertThatThrownBy(order::advance)
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(OrderErrorCodes.ORDER_TRANSITION_INVALID));
    }

    @Test
    @DisplayName("Cancels an order still in the RECEIVED state")
    void givenReceivedOrder_whenCancelling_thenCancelled() {
        Order order = Order.place(UUID.randomUUID(), CONTACT, DeliveryType.DELIVERY, address(),
            List.of(draft(UUID.randomUUID(), 1)));

        order.cancel();

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    @DisplayName("Rejects cancelling an order outside the cancellation window")
    void givenDispatchedOrder_whenCancelling_thenThrowCancelNotAllowed() {
        Order order = Order.place(UUID.randomUUID(), CONTACT, DeliveryType.DELIVERY, address(),
            List.of(draft(UUID.randomUUID(), 1)));
        order.advance();
        order.advance();

        assertThatThrownBy(order::cancel)
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(OrderErrorCodes.ORDER_CANCEL_NOT_ALLOWED));
    }
}
