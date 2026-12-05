package com.pizzify.kitchen.application.common;

import com.pizzify.kitchen.domain.aggregate.KitchenTicket;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record KitchenTicketResponse(
    UUID id,
    UUID orderId,
    String status,
    List<TicketItemResponse> items,
    Instant openedAt,
    Instant startedAt,
    Instant readyAt,
    Instant cancelledAt
) {

    public static KitchenTicketResponse from(final KitchenTicket ticket) {
        final List<TicketItemResponse> items = ticket.getItems().stream()
            .map(TicketItemResponse::from)
            .toList();
        return new KitchenTicketResponse(
            ticket.getId().getValue(),
            ticket.getOrderId(),
            ticket.getStatus().name(),
            items,
            ticket.getOpenedAt(),
            ticket.getStartedAt(),
            ticket.getReadyAt(),
            ticket.getCancelledAt());
    }
}
