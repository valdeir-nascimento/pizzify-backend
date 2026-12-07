package com.pizzify.notification.application.facade;

import com.pizzify.notification.application.common.NotificationResponse;
import com.pizzify.notification.application.retrieve.get.GetNotificationByIdQuery;
import com.pizzify.notification.application.retrieve.get.GetNotificationByIdUseCase;
import com.pizzify.notification.application.retrieve.list.ListNotificationsQuery;
import com.pizzify.notification.application.retrieve.list.ListNotificationsUseCase;
import com.pizzify.notification.application.retrieve.listbyorder.ListNotificationsByOrderQuery;
import com.pizzify.notification.application.retrieve.listbyorder.ListNotificationsByOrderUseCase;
import com.pizzify.notification.application.retry.RetryNotificationCommand;
import com.pizzify.notification.application.retry.RetryNotificationUseCase;
import com.pizzify.notification.application.send.SendNotificationCommand;
import com.pizzify.notification.application.send.SendNotificationUseCase;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationFacadeApplicationService implements NotificationFacade {

    private final SendNotificationUseCase sendNotificationUseCase;
    private final RetryNotificationUseCase retryNotificationUseCase;
    private final GetNotificationByIdUseCase getNotificationByIdUseCase;
    private final ListNotificationsByOrderUseCase listNotificationsByOrderUseCase;
    private final ListNotificationsUseCase listNotificationsUseCase;

    @Override
    public Result<NotificationResponse> send(final SendNotificationCommand command) {
        return sendNotificationUseCase.execute(command);
    }

    @Override
    public Result<NotificationResponse> retry(final RetryNotificationCommand command) {
        return retryNotificationUseCase.execute(command);
    }

    @Override
    public Result<NotificationResponse> getById(final GetNotificationByIdQuery query) {
        return getNotificationByIdUseCase.execute(query);
    }

    @Override
    public Result<List<NotificationResponse>> listByOrder(final ListNotificationsByOrderQuery query) {
        return listNotificationsByOrderUseCase.execute(query);
    }

    @Override
    public Result<PageResult<NotificationResponse>> list(final ListNotificationsQuery query) {
        return listNotificationsUseCase.execute(query);
    }
}
