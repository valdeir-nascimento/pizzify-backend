package com.pizzify.order.application.cancel;

import com.pizzify.order.application.common.OrderRefusals;
import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.order.domain.aggregate.Order;
import com.pizzify.order.domain.aggregate.OrderId;
import com.pizzify.order.domain.gateway.OrderPersistenceGateway;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CancelOrderUseCaseImpl implements CancelOrderUseCase {

    private final OrderPersistenceGateway orderPersistence;

    @Override
    @Transactional
    public Result<OrderResponse> execute(final CancelOrderCommand command) {
        return orderPersistence.findById(OrderId.of(command.id()))
            .map(this::cancel)
            .orElseGet(() -> Result.failure(OrderRefusals.orderNotFound()));
    }

    private Result<OrderResponse> cancel(final Order order) {
        final Notification notification = Notification.create();
        notification.validate(() -> {
            order.cancel();
            return order;
        });
        if (notification.hasErrors()) {
            return Result.failure(OrderRefusals.from(notification));
        }
        orderPersistence.save(order);
        return Result.success(OrderResponse.from(order));
    }
}
