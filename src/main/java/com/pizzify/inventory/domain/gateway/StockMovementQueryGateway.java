package com.pizzify.inventory.domain.gateway;

import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.aggregate.StockMovement;
import com.pizzify.inventory.domain.enums.MovementType;

import java.time.Instant;
import java.util.List;

/**
 * Porta de leitura do histórico de movimentações de um insumo. {@code type}/{@code from}/{@code to} são
 * opcionais ({@code null} = sem filtro).
 */
public interface StockMovementQueryGateway {

    List<StockMovement> findByItem(StockItemId itemId, MovementType type, Instant from, Instant to, int page, int size);

    long count(StockItemId itemId, MovementType type, Instant from, Instant to);
}
