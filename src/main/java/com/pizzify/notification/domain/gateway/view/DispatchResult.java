package com.pizzify.notification.domain.gateway.view;

public record DispatchResult(boolean delivered, String reason) {

    public static DispatchResult sent() {
        return new DispatchResult(true, null);
    }

    public static DispatchResult failed(final String reason) {
        return new DispatchResult(false, reason);
    }

    public boolean isSent() {
        return delivered;
    }
}
