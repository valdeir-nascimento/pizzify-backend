package com.pizzify.notification.application.retrieve.get;

import com.pizzify.notification.application.common.NotificationResponse;
import com.pizzify.shared.application.QueryUseCase;

public interface GetNotificationByIdUseCase extends QueryUseCase<GetNotificationByIdQuery, NotificationResponse> {
}
