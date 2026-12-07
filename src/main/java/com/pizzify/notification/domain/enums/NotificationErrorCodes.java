package com.pizzify.notification.domain.enums;

import com.pizzify.shared.domain.ErrorCode;

public enum NotificationErrorCodes implements ErrorCode {

    NOTIFICATION_NOT_FOUND("notification.not_found"),
    NOTIFICATION_ORDER_NOT_FOUND("notification.order.not_found"),
    NOTIFICATION_CUSTOMER_NOT_FOUND("notification.customer.not_found"),
    NOTIFICATION_CONTACT_MISSING("notification.customer.contact.missing"),
    NOTIFICATION_DUPLICATE("notification.duplicate"),
    NOTIFICATION_ALREADY_SENT("notification.already_sent"),
    NOTIFICATION_RECIPIENT_INVALID("notification.recipient.invalid"),
    NOTIFICATION_CONTENT_REQUIRED("notification.content.required"),
    NOTIFICATION_VALIDATION_FAILED("notification.validation_failed");

    private final String code;

    NotificationErrorCodes(final String code) {
        this.code = code;
    }

    @Override
    public String code() {
        return code;
    }
}
