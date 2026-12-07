package com.pizzify.notification.domain.gateway.view;

import java.util.UUID;

public record OrderRef(UUID orderId, UUID customerId) {
}
