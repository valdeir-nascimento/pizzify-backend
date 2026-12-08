package com.pizzify.notification.application.retrieve.listbyorder;

import com.pizzify.notification.application.common.NotificationResponse;
import com.pizzify.notification.domain.gateway.NotificationQueryGateway;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListNotificationsByOrderUseCaseImpl implements ListNotificationsByOrderUseCase {

    private final NotificationQueryGateway query;

    @Override
    @Transactional(readOnly = true)
    public Result<List<NotificationResponse>> execute(final ListNotificationsByOrderQuery q) {
        final List<NotificationResponse> content = query.findByOrderId(q.orderId()).stream()
            .map(NotificationResponse::from)
            .toList();
        return Result.success(content);
    }
}
