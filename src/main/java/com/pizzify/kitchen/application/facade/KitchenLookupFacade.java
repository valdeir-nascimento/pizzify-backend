package com.pizzify.kitchen.application.facade;

import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.kitchen.application.retrieve.get.GetKitchenTicketByIdQuery;
import com.pizzify.kitchen.application.retrieve.get.GetKitchenTicketByOrderQuery;
import com.pizzify.kitchen.application.retrieve.queue.ListProductionQueueQuery;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;

public interface KitchenLookupFacade {

    Result<KitchenTicketResponse> getById(GetKitchenTicketByIdQuery query);

    Result<KitchenTicketResponse> getByOrder(GetKitchenTicketByOrderQuery query);

    Result<PageResult<KitchenTicketResponse>> queue(ListProductionQueueQuery query);
}
