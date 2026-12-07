package com.pizzify.order.domain.enums;

/**
 * Etapa atual do pedido no ciclo de vida (STATUS-001). Caminho dependente do tipo de entrega:
 *
 * <ul>
 *   <li>DELIVERY: {@code RECEIVED → PREPARING → OUT_FOR_DELIVERY → DELIVERED}</li>
 *   <li>PICKUP:   {@code RECEIVED → PREPARING → READY_FOR_PICKUP → DELIVERED}</li>
 * </ul>
 * <p>
 * {@code CANCELLED} é alcançável apenas a partir de {@code RECEIVED}/{@code PREPARING}. Terminais:
 * {@code DELIVERED} e {@code CANCELLED}.
 */
public enum OrderStatus {

    RECEIVED,
    PREPARING,
    OUT_FOR_DELIVERY,
    READY_FOR_PICKUP,
    DELIVERED,
    CANCELLED;

    public boolean isTerminal() {
        return this == DELIVERED || this == CANCELLED;
    }
}
