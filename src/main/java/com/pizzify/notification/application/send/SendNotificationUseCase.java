package com.pizzify.notification.application.send;

import com.pizzify.notification.application.common.NotificationResponse;
import com.pizzify.shared.application.CommandUseCase;

public interface SendNotificationUseCase extends CommandUseCase<SendNotificationCommand, NotificationResponse> {
}
