package com.pizzify.delivery.application.register;

import com.pizzify.delivery.application.common.DeliveryResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record RegisterDeliveryCommand(UUID orderId) implements Command<DeliveryResponse> {
}
