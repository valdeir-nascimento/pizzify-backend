package com.pizzify.notification.application.facade;

import com.pizzify.notification.application.common.NotificationResponse;
import com.pizzify.notification.application.retrieve.get.GetNotificationByIdQuery;
import com.pizzify.notification.application.retrieve.list.ListNotificationsQuery;
import com.pizzify.notification.application.retrieve.listbyorder.ListNotificationsByOrderQuery;
import com.pizzify.notification.application.retry.RetryNotificationCommand;
import com.pizzify.notification.application.send.SendNotificationCommand;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;

import java.util.List;

public interface NotificationFacade {

    Result<NotificationResponse> send(SendNotificationCommand command);

    Result<NotificationResponse> retry(RetryNotificationCommand command);

    Result<NotificationResponse> getById(GetNotificationByIdQuery query);

    Result<List<NotificationResponse>> listByOrder(ListNotificationsByOrderQuery query);

    Result<PageResult<NotificationResponse>> list(ListNotificationsQuery query);
}
