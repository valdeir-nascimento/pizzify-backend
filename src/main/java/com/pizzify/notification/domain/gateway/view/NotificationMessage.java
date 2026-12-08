package com.pizzify.notification.domain.gateway.view;

import com.pizzify.notification.domain.enums.NotificationChannel;
import com.pizzify.notification.domain.valueobject.Recipient;

public record NotificationMessage(NotificationChannel channel, Recipient recipient, String content) {
}
