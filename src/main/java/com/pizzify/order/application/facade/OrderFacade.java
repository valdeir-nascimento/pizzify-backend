package com.pizzify.order.application.facade;

import com.pizzify.order.application.cancel.CancelOrderCommand;
import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.order.application.retrieve.list.ListOrdersQuery;
import com.pizzify.order.application.place.PlaceOrderCommand;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;

/**
 * Porta pública completa do contexto {@code order}, usada pela própria apresentação do order.
 *
 * <p>Compõe (ISP) as portas estreitas publicadas para outros contextos — {@link OrderProgressionFacade}
 * ({@code advance}), {@link OrderLookupFacade} ({@code getById}) e {@link OrderReportingFacade}
 * ({@code findSales}) — e acrescenta as operações restritas ao próprio order ({@code place},
 * {@code list}, {@code cancel}). Consumidores externos dependem apenas das portas estreitas, nunca desta.
 */
public interface OrderFacade extends OrderProgressionFacade, OrderLookupFacade, OrderReportingFacade {
    Result<OrderResponse> place(PlaceOrderCommand command);

    Result<PageResult<OrderResponse>> list(ListOrdersQuery query);

    Result<OrderResponse> cancel(CancelOrderCommand command);
}
