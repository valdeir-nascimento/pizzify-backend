package com.pizzify.kitchen.application.common;

import com.pizzify.kitchen.domain.aggregate.TicketItem;

import java.util.UUID;

public record TicketItemResponse(
    UUID productId,
    String productName,
    int quantity
) {
    public static TicketItemResponse from(final TicketItem item) {
        return new TicketItemResponse(item.getProductId(), item.getProductName(), item.getQuantity());
    }
}
