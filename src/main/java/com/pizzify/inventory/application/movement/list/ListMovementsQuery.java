package com.pizzify.inventory.application.movement.list;

import com.pizzify.inventory.application.common.StockMovementResponse;
import com.pizzify.inventory.domain.enums.MovementType;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Query;

import java.time.Instant;
import java.util.UUID;

/**
 * Histórico paginado de movimentações de um insumo. {@code type}/{@code from}/{@code to} são opcionais
 * ({@code null} = sem filtro).
 */
public record ListMovementsQuery(UUID itemId, MovementType type, Instant from, Instant to, int page, int size)
    implements Query<PageResult<StockMovementResponse>> {
}
