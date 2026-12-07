package com.pizzify.inventory.domain.gateway.view;

import java.util.List;
import java.util.UUID;

public record OrderItemsView(UUID orderId, String status, List<OrderLineView> lines) {
}
