package com.pizzify.notification.domain.enums;

/**
 * Estado de um aviso. Fluxo:
 *
 * <ul>
 *   <li>{@code PENDING → SENT} (entrega bem-sucedida)</li>
 *   <li>desvio {@code PENDING → FAILED}; retentativa {@code FAILED → SENT}/{@code FAILED → FAILED}</li>
 * </ul>
 * Único terminal: {@code SENT}. {@code FAILED} é não-terminal (permite retentativa).
 */
public enum NotificationStatus {

    PENDING,
    SENT,
    FAILED;

    public boolean isTerminal() {
        return this == SENT;
    }

    public boolean isRetryable() {
        return this == FAILED;
    }
}
