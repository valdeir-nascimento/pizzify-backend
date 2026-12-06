package com.pizzify.delivery.application.confirm;

import com.pizzify.delivery.application.common.DeliveryResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record ConfirmDeliveryCommand(UUID id) implements Command<DeliveryResponse> {
}
