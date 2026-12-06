package com.pizzify.kitchen.domain.gateway.view;

import com.pizzify.kitchen.domain.enums.ProductionStatus;

import java.time.Instant;

/**
 * Projeção de leitura de uma comanda para o relatório de produção da cozinha (008). Carrega apenas os
 * campos escalares necessários (status e marcos de tempo) — nunca os itens da comanda — para a porta
 * pública publicada ao contexto {@code reporting}. Não é um agregado do domínio Cozinha.
 *
 * @param status   situação da comanda no instante da leitura
 * @param openedAt instante de abertura (entrada na fila)
 * @param readyAt  instante em que ficou pronta, ou {@code null} se ainda não ficou
 */
public record KitchenProductionRow(
    ProductionStatus status,
    Instant openedAt,
    Instant readyAt
) {
}
