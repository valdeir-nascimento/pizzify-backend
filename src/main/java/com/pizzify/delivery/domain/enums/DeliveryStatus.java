package com.pizzify.delivery.domain.enums;

/**
 * Estado de uma entrega. Fluxo:
 *
 * <ul>
 *   <li>{@code AWAITING_DISPATCH → EN_ROUTE → DELIVERED}</li>
 *   <li>desvio {@code EN_ROUTE → FAILED}; reespacho {@code FAILED → EN_ROUTE}</li>
 * </ul>
 * Único terminal: {@code DELIVERED}. {@code FAILED} é não-terminal (permite reespacho).
 */
public enum DeliveryStatus {

    AWAITING_DISPATCH,
    EN_ROUTE,
    DELIVERED,
    FAILED;

    public boolean isTerminal() {
        return this == DELIVERED;
    }
}
