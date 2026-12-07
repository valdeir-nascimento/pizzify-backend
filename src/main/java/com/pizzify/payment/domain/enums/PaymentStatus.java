package com.pizzify.payment.domain.enums;

/**
 * Estado de um pagamento. Fluxo:
 *
 * <ul>
 *   <li>{@code PENDING → PAID}</li>
 *   <li>desvio {@code PENDING → FAILED}; retentativa {@code FAILED → PENDING}</li>
 *   <li>estorno {@code PAID → REFUNDED}</li>
 * </ul>
 * Único terminal: {@code REFUNDED}. {@code FAILED} é não-terminal (permite retentativa).
 */
public enum PaymentStatus {

    PENDING,
    PAID,
    FAILED,
    REFUNDED;

    public boolean isTerminal() {
        return this == REFUNDED;
    }
}
