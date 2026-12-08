package com.pizzify.order.application.facade;

import com.pizzify.order.application.cancel.CancelOrderCommand;
import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.order.application.place.PlaceOrderCommand;
import com.pizzify.order.application.retrieve.list.ListOrdersQuery;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;

public interface OrderFacade extends OrderProgressionFacade, OrderLookupFacade, OrderReportingFacade {
    Result<OrderResponse> place(PlaceOrderCommand command);

    Result<PageResult<OrderResponse>> list(ListOrdersQuery query);

    Result<OrderResponse> cancel(CancelOrderCommand command);
}
