package com.pizzify.order.application.retrieve.list;

import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.order.domain.enums.OrderStatus;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Query;

import java.util.UUID;

public record ListOrdersQuery(int page, int size, UUID customerId, OrderStatus status) implements Query<PageResult<OrderResponse>> {
}
