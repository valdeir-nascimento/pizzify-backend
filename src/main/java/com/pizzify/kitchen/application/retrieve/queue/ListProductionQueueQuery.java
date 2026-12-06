package com.pizzify.kitchen.application.retrieve.queue;

import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.kitchen.domain.enums.ProductionStatus;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Query;

public record ListProductionQueueQuery(int page, int size, ProductionStatus status)
    implements Query<PageResult<KitchenTicketResponse>> {
}
