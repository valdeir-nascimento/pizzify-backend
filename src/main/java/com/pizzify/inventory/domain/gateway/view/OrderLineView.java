package com.pizzify.inventory.domain.gateway.view;

import java.util.UUID;

public record OrderLineView(UUID productId, int quantity) {
}
