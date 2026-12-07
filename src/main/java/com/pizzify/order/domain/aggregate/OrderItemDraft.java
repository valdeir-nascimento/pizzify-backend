package com.pizzify.order.domain.aggregate;

import com.pizzify.order.domain.valueobject.Money;

import java.util.UUID;

public record OrderItemDraft(UUID productId, String productName, Money unitPrice, int quantity) {
}
