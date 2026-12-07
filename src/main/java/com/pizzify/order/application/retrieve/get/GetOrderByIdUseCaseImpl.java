package com.pizzify.order.application.retrieve.get;

import com.pizzify.order.application.common.OrderRefusals;
import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.order.domain.aggregate.OrderId;
import com.pizzify.order.domain.gateway.OrderPersistenceGateway;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetOrderByIdUseCaseImpl implements GetOrderByIdUseCase {

    private final OrderPersistenceGateway orderPersistence;

    @Override
    @Transactional(readOnly = true)
    public Result<OrderResponse> execute(final GetOrderByIdQuery query) {
        return orderPersistence.findById(OrderId.of(query.id()))
            .map(order -> Result.success(OrderResponse.from(order)))
            .orElseGet(() -> Result.failure(OrderRefusals.orderNotFound()));
    }
}
