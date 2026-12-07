package com.pizzify.notification.application.retrieve.listbyorder;

import com.pizzify.notification.application.common.NotificationResponse;
import com.pizzify.shared.application.QueryUseCase;

import java.util.List;

public interface ListNotificationsByOrderUseCase
    extends QueryUseCase<ListNotificationsByOrderQuery, List<NotificationResponse>> {
}
