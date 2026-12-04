package com.pizzify.shared.application;

public record NotificationError(String code, String message, String field) {

    public static NotificationError of(String code, String message, String field) {
        return new NotificationError(code, message, field);
    }

    public static NotificationError of(String code, String message) {
        return new NotificationError(code, message, null);
    }
}
