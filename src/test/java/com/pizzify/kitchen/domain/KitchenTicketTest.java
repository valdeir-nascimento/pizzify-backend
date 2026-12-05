package com.pizzify.kitchen.domain;

import com.pizzify.kitchen.domain.aggregate.KitchenTicket;
import com.pizzify.kitchen.domain.aggregate.TicketItemDraft;
import com.pizzify.kitchen.domain.enums.KitchenErrorCodes;
import com.pizzify.kitchen.domain.enums.ProductionStatus;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("KitchenTicket aggregate")
class KitchenTicketTest {

    private static TicketItemDraft draft(final UUID productId, final int quantity) {
        return new TicketItemDraft(productId, "Margherita", quantity);
    }

    private static KitchenTicket queued() {
        return KitchenTicket.open(UUID.randomUUID(), List.of(draft(UUID.randomUUID(), 2)));
    }

    @Test
    @DisplayName("Opens a ticket born QUEUED with the snapshot and openedAt stamped")
    void givenPreparingOrderLines_whenOpening_thenQueuedWithSnapshot() {
        UUID orderId = UUID.randomUUID();

        KitchenTicket ticket = KitchenTicket.open(orderId, List.of(draft(UUID.randomUUID(), 2)));

        assertThat(ticket.getStatus()).isEqualTo(ProductionStatus.QUEUED);
        assertThat(ticket.getOrderId()).isEqualTo(orderId);
        assertThat(ticket.getItems()).hasSize(1);
        assertThat(ticket.getItems().getFirst().getQuantity()).isEqualTo(2);
        assertThat(ticket.getOpenedAt()).isNotNull();
        assertThat(ticket.getStartedAt()).isNull();
        assertThat(ticket.getReadyAt()).isNull();
        assertThat(ticket.getCancelledAt()).isNull();
    }

    @Test
    @DisplayName("Rejects a ticket with no items")
    void givenNoItems_whenOpening_thenThrowItemsRequired() {
        assertThatThrownBy(() -> KitchenTicket.open(UUID.randomUUID(), List.of()))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(KitchenErrorCodes.KITCHEN_ITEMS_REQUIRED));
    }

    @Test
    @DisplayName("Rejects an item quantity below 1")
    void givenZeroQuantity_whenOpening_thenThrowQuantityInvalid() {
        assertThatThrownBy(() -> KitchenTicket.open(UUID.randomUUID(), List.of(draft(UUID.randomUUID(), 0))))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(KitchenErrorCodes.KITCHEN_ITEM_QUANTITY_INVALID));
    }

    @Test
    @DisplayName("Starts preparation QUEUED -> IN_PROGRESS stamping startedAt")
    void givenQueuedTicket_whenStarting_thenInProgressWithStartedAt() {
        KitchenTicket ticket = queued();

        ticket.startPreparation();

        assertThat(ticket.getStatus()).isEqualTo(ProductionStatus.IN_PROGRESS);
        assertThat(ticket.getStartedAt()).isNotNull();
    }

    @Test
    @DisplayName("Marks ready IN_PROGRESS -> READY stamping readyAt")
    void givenInProgressTicket_whenMarkingReady_thenReadyWithReadyAt() {
        KitchenTicket ticket = queued();
        ticket.startPreparation();

        ticket.markReady();

        assertThat(ticket.getStatus()).isEqualTo(ProductionStatus.READY);
        assertThat(ticket.getReadyAt()).isNotNull();
    }

    @Test
    @DisplayName("Cancels a QUEUED ticket stamping cancelledAt")
    void givenQueuedTicket_whenCancelling_thenCancelled() {
        KitchenTicket ticket = queued();

        ticket.cancel();

        assertThat(ticket.getStatus()).isEqualTo(ProductionStatus.CANCELLED);
        assertThat(ticket.getCancelledAt()).isNotNull();
    }

    @Test
    @DisplayName("Cancels an IN_PROGRESS ticket")
    void givenInProgressTicket_whenCancelling_thenCancelled() {
        KitchenTicket ticket = queued();
        ticket.startPreparation();

        ticket.cancel();

        assertThat(ticket.getStatus()).isEqualTo(ProductionStatus.CANCELLED);
    }

    @Test
    @DisplayName("Rejects marking ready without starting (out of order)")
    void givenQueuedTicket_whenMarkingReady_thenThrowTransitionInvalid() {
        KitchenTicket ticket = queued();

        assertThatThrownBy(ticket::markReady)
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(KitchenErrorCodes.KITCHEN_TRANSITION_INVALID));
    }

    @Test
    @DisplayName("Rejects starting a ticket already in progress")
    void givenInProgressTicket_whenStarting_thenThrowTransitionInvalid() {
        KitchenTicket ticket = queued();
        ticket.startPreparation();

        assertThatThrownBy(ticket::startPreparation)
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(KitchenErrorCodes.KITCHEN_TRANSITION_INVALID));
    }

    @Test
    @DisplayName("Rejects starting a terminal (READY) ticket")
    void givenReadyTicket_whenStarting_thenThrowTransitionInvalid() {
        KitchenTicket ticket = queued();
        ticket.startPreparation();
        ticket.markReady();

        assertThatThrownBy(ticket::startPreparation)
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(KitchenErrorCodes.KITCHEN_TRANSITION_INVALID));
    }

    @Test
    @DisplayName("Rejects cancelling a READY ticket (outside the window)")
    void givenReadyTicket_whenCancelling_thenThrowCancelNotAllowed() {
        KitchenTicket ticket = queued();
        ticket.startPreparation();
        ticket.markReady();

        assertThatThrownBy(ticket::cancel)
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(KitchenErrorCodes.KITCHEN_CANCEL_NOT_ALLOWED));
    }

    @Test
    @DisplayName("Rejects cancelling an already CANCELLED ticket")
    void givenCancelledTicket_whenCancelling_thenThrowCancelNotAllowed() {
        KitchenTicket ticket = queued();
        ticket.cancel();

        assertThatThrownBy(ticket::cancel)
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .containsExactly(KitchenErrorCodes.KITCHEN_CANCEL_NOT_ALLOWED));
    }
}
