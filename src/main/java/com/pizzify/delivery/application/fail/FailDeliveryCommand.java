package com.pizzify.delivery.application.fail;

import com.pizzify.delivery.application.common.DeliveryResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record FailDeliveryCommand(UUID id, String reason) implements Command<DeliveryResponse> {
}
