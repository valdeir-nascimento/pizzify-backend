package com.pizzify.inventory.domain.enums;

/**
 * Tipo de movimentação de estoque: entrada (+), saída (−, consumo), ajuste (acerta o saldo para o valor
 * apurado) e perda (−, descarte/quebra).
 */
public enum MovementType {

    ENTRY,
    ISSUE,
    ADJUSTMENT,
    LOSS
}
