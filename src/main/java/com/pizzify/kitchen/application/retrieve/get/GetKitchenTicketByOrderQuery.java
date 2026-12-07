package com.pizzify.kitchen.application.retrieve.get;

import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.shared.application.Query;

import java.util.UUID;

public record GetKitchenTicketByOrderQuery(UUID orderId) implements Query<KitchenTicketResponse> {
}
