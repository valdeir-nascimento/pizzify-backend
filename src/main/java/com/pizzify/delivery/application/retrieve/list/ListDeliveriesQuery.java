package com.pizzify.delivery.application.retrieve.list;

import com.pizzify.delivery.application.common.DeliveryResponse;
import com.pizzify.delivery.domain.enums.DeliveryStatus;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Query;

import java.util.UUID;

public record ListDeliveriesQuery(int page, int size, DeliveryStatus status, UUID courierId)
    implements Query<PageResult<DeliveryResponse>> {
}
