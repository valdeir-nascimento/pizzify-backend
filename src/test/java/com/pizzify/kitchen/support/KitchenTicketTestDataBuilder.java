package com.pizzify.kitchen.support;

import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.kitchen.domain.aggregate.KitchenTicket;
import com.pizzify.kitchen.domain.aggregate.KitchenTicketId;
import com.pizzify.kitchen.domain.aggregate.TicketItem;
import com.pizzify.kitchen.domain.aggregate.TicketItemId;
import com.pizzify.kitchen.domain.enums.ProductionStatus;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Test Data Builder do agregado {@link KitchenTicket}: monta uma comanda já existente (reconstituída)
 * com valores padrão válidos, sobrescritos de forma fluente só onde o teste se importa
 * (ex.: {@code anInProgressTicket().build()}). Carimba os marcos de tempo coerentes com o
 * {@code status} escolhido.
 */
public final class KitchenTicketTestDataBuilder {

    private KitchenTicketId id = KitchenTicketId.newId();
    private UUID orderId = UUID.randomUUID();
    private List<TicketItem> items = new ArrayList<>(List.of(defaultItem()));
    private ProductionStatus status = ProductionStatus.QUEUED;
    private Instant openedAt = Instant.now();
    private Instant startedAt = null;
    private Instant readyAt = null;
    private Instant cancelledAt = null;

    private KitchenTicketTestDataBuilder() {
    }

    public static KitchenTicketTestDataBuilder aQueuedTicket() {
        return new KitchenTicketTestDataBuilder();
    }

    public static KitchenTicketTestDataBuilder anInProgressTicket() {
        return new KitchenTicketTestDataBuilder().withStatus(ProductionStatus.IN_PROGRESS);
    }

    private static TicketItem defaultItem() {
        return TicketItem.builder()
            .id(TicketItemId.newId())
            .productId(UUID.randomUUID())
            .productName("Margherita")
            .quantity(2)
            .build();
    }

    public KitchenTicketTestDataBuilder withId(final KitchenTicketId id) {
        this.id = id;
        return this;
    }

    public KitchenTicketTestDataBuilder withOrderId(final UUID orderId) {
        this.orderId = orderId;
        return this;
    }

    public KitchenTicketTestDataBuilder withStatus(final ProductionStatus status) {
        this.status = status;
        this.startedAt = (status == ProductionStatus.IN_PROGRESS || status == ProductionStatus.READY)
            ? Instant.now() : null;
        this.readyAt = status == ProductionStatus.READY ? Instant.now() : null;
        this.cancelledAt = status == ProductionStatus.CANCELLED ? Instant.now() : null;
        return this;
    }

    public KitchenTicketTestDataBuilder withItems(final List<TicketItem> items) {
        this.items = new ArrayList<>(items);
        return this;
    }

    public KitchenTicket build() {
        return KitchenTicket.builder()
            .id(id)
            .orderId(orderId)
            .items(items)
            .status(status)
            .openedAt(openedAt)
            .startedAt(startedAt)
            .readyAt(readyAt)
            .cancelledAt(cancelledAt)
            .build();
    }

    public KitchenTicketResponse buildResponse() {
        return KitchenTicketResponse.from(build());
    }
}
