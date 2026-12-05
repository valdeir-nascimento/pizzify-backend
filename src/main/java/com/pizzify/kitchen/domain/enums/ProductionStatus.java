package com.pizzify.kitchen.domain.enums;

/**
 * Estado de produção de uma comanda. Fluxo estrito, uma etapa por vez:
 *
 * <ul>
 *   <li>{@code QUEUED → IN_PROGRESS → READY}</li>
 *   <li>{@code CANCELLED} alcançável só de {@code QUEUED}/{@code IN_PROGRESS}.</li>
 * </ul>
 * Terminais: {@code READY} e {@code CANCELLED}.
 */
public enum ProductionStatus {

    QUEUED,
    IN_PROGRESS,
    READY,
    CANCELLED;

    public boolean isTerminal() {
        return this == READY || this == CANCELLED;
    }
}
