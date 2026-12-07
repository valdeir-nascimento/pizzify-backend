package com.pizzify.kitchen.application.retrieve.queue;

import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.QueryUseCase;

public interface ListProductionQueueUseCase extends QueryUseCase<ListProductionQueueQuery, PageResult<KitchenTicketResponse>> {
}
