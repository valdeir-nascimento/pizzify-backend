package com.pizzify.inventory.application.consumption.retrieve.getbyorder;

import com.pizzify.inventory.application.common.OrderConsumptionResponse;
import com.pizzify.shared.application.Query;

import java.util.UUID;

public record GetConsumptionByOrderQuery(UUID orderId) implements Query<OrderConsumptionResponse> {
}
