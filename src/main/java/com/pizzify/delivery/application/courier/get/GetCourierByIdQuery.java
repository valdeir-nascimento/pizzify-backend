package com.pizzify.delivery.application.courier.get;

import com.pizzify.delivery.application.common.CourierResponse;
import com.pizzify.shared.application.Query;

import java.util.UUID;

public record GetCourierByIdQuery(UUID id) implements Query<CourierResponse> {
}
