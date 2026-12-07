package com.pizzify.delivery.application.courier.deactivate;

import com.pizzify.delivery.application.common.CourierResponse;
import com.pizzify.shared.application.Command;

import java.util.UUID;

public record DeactivateCourierCommand(UUID id) implements Command<CourierResponse> {
}
