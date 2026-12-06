package com.pizzify.kitchen.application.common;

import com.pizzify.kitchen.domain.gateway.view.KitchenProductionRow;

import java.time.Instant;

/**
 * View publicada ao contexto {@code reporting} (008) de uma comanda no período, com a situação já
 * exposta como {@code String} (nome do status) para não vazar o enum {@code ProductionStatus} do
 * domínio Cozinha. Contrato estreito e agnóstico de consumidor.
 *
 * @param status   nome da situação da comanda (ex.: {@code QUEUED}, {@code IN_PROGRESS}, {@code READY}, {@code CANCELLED})
 * @param openedAt instante de abertura (entrada na fila)
 * @param readyAt  instante em que ficou pronta, ou {@code null} se ainda não ficou
 */
public record KitchenProductionView(
    String status,
    Instant openedAt,
    Instant readyAt
) {

    public static KitchenProductionView from(final KitchenProductionRow row) {
        return new KitchenProductionView(
            row.status().name(),
            row.openedAt(),
            row.readyAt());
    }
}
