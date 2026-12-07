package com.pizzify.delivery.application.retrieve.getbyorder;

import com.pizzify.delivery.application.common.DeliveryResponse;
import com.pizzify.shared.application.Query;

import java.util.UUID;

public record GetDeliveryByOrderQuery(UUID orderId) implements Query<DeliveryResponse> {
}
