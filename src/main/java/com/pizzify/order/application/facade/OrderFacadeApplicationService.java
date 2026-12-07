package com.pizzify.order.application.facade;

import com.pizzify.order.application.advance.AdvanceOrderStatusCommand;
import com.pizzify.order.application.advance.AdvanceOrderStatusUseCase;
import com.pizzify.order.application.cancel.CancelOrderCommand;
import com.pizzify.order.application.cancel.CancelOrderUseCase;
import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.order.application.retrieve.get.GetOrderByIdQuery;
import com.pizzify.order.application.retrieve.get.GetOrderByIdUseCase;
import com.pizzify.order.application.retrieve.list.ListOrdersQuery;
import com.pizzify.order.application.retrieve.list.ListOrdersUseCase;
import com.pizzify.order.application.place.PlaceOrderCommand;
import com.pizzify.order.application.place.PlaceOrderUseCase;
import com.pizzify.order.domain.gateway.OrderQueryGateway;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderFacadeApplicationService implements OrderFacade {

    private final PlaceOrderUseCase placeOrderUseCase;
    private final GetOrderByIdUseCase getOrderByIdUseCase;
    private final ListOrdersUseCase listOrdersUseCase;
    private final AdvanceOrderStatusUseCase advanceOrderStatusUseCase;
    private final CancelOrderUseCase cancelOrderUseCase;
    private final OrderQueryGateway orderQueryGateway;

    @Override
    public Result<OrderResponse> place(final PlaceOrderCommand command) {
        return placeOrderUseCase.execute(command);
    }

    @Override
    public Result<OrderResponse> getById(final GetOrderByIdQuery query) {
        return getOrderByIdUseCase.execute(query);
    }

    @Override
    public Result<PageResult<OrderResponse>> list(final ListOrdersQuery query) {
        return listOrdersUseCase.execute(query);
    }

    @Override
    public Result<OrderResponse> advance(final AdvanceOrderStatusCommand command) {
        return advanceOrderStatusUseCase.execute(command);
    }

    @Override
    public Result<OrderResponse> cancel(final CancelOrderCommand command) {
        return cancelOrderUseCase.execute(command);
    }

    /**
     * Porta de leitura publicada ao contexto {@code reporting} (008). Carrega os pedidos criados no
     * intervalo, com seus itens, sob uma transação somente-leitura própria — o carregamento lazy das
     * linhas acontece aqui, nunca no consumidor.
     */
    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> findSales(final Instant from, final Instant to) {
        return orderQueryGateway.findCreatedBetween(from, to).stream()
            .map(OrderResponse::from)
            .toList();
    }
}
