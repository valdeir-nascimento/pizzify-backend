package com.pizzify.notification.domain.service;

import com.pizzify.notification.domain.valueobject.Recipient;

import java.util.UUID;

public record ResolvedRecipient(UUID customerId, Recipient recipient) {
}
