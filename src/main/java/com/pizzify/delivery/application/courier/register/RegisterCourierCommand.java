package com.pizzify.delivery.application.courier.register;

import com.pizzify.delivery.application.common.CourierResponse;
import com.pizzify.shared.application.Command;

public record RegisterCourierCommand(String name, String phone) implements Command<CourierResponse> {
}
