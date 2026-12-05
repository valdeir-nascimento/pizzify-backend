package com.pizzify.order.application.facade;

import com.pizzify.order.application.advance.AdvanceOrderStatusCommand;
import com.pizzify.order.application.cancel.CancelOrderCommand;
import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.order.application.get.GetOrderByIdQuery;
import com.pizzify.order.application.list.ListOrdersQuery;
import com.pizzify.order.application.place.PlaceOrderCommand;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;

public interface OrderFacade {
    Result<OrderResponse> place(PlaceOrderCommand command);

    Result<OrderResponse> getById(GetOrderByIdQuery query);

    Result<PageResult<OrderResponse>> list(ListOrdersQuery query);

    Result<OrderResponse> advance(AdvanceOrderStatusCommand command);

    Result<OrderResponse> cancel(CancelOrderCommand command);
}
