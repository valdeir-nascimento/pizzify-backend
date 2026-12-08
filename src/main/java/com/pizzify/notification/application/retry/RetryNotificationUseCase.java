package com.pizzify.notification.application.retry;

import com.pizzify.notification.application.common.NotificationResponse;
import com.pizzify.shared.application.CommandUseCase;

public interface RetryNotificationUseCase extends CommandUseCase<RetryNotificationCommand, NotificationResponse> {
}
