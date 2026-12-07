package com.pizzify.inventory.domain.gateway;

import com.pizzify.inventory.domain.aggregate.StockMovement;

import java.util.List;

/**
 * Porta de persistência do ledger de movimentações. {@code saveAll} atende à baixa por pedido (US6), que
 * gera várias saídas de uma vez. Consulta (histórico) fica na US4 ({@code StockMovementQueryGateway}).
 */
public interface StockMovementPersistenceGateway {

    StockMovement save(StockMovement movement);

    List<StockMovement> saveAll(List<StockMovement> movements);
}
