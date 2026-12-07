package com.pizzify.delivery.application.retrieve.get;

import com.pizzify.delivery.application.common.DeliveryResponse;
import com.pizzify.shared.application.Query;

import java.util.UUID;

public record GetDeliveryByIdQuery(UUID id) implements Query<DeliveryResponse> {
}
