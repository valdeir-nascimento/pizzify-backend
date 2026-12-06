package com.pizzify.delivery.application.dispatch;

import com.pizzify.delivery.application.common.DeliveryResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record DispatchDeliveryCommand(UUID id, UUID courierId) implements Command<DeliveryResponse> {
}
