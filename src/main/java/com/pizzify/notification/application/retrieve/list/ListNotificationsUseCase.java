package com.pizzify.notification.application.retrieve.list;

import com.pizzify.notification.application.common.NotificationResponse;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.QueryUseCase;

public interface ListNotificationsUseCase
    extends QueryUseCase<ListNotificationsQuery, PageResult<NotificationResponse>> {
}
