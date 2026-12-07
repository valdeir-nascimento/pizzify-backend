package com.pizzify.kitchen.domain.aggregate;

import java.util.UUID;

public record TicketItemDraft(UUID productId, String productName, int quantity) {
}
