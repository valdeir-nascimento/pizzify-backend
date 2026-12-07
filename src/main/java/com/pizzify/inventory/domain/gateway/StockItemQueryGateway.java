package com.pizzify.inventory.domain.gateway;

import com.pizzify.inventory.domain.aggregate.StockItem;
import com.pizzify.inventory.domain.enums.StockItemStatus;

import java.util.List;

/**
 * Porta de leitura/listagem do insumo (query). {@code status}/{@code name} são opcionais ({@code null} =
 * todos). Ampliada na US3 com {@code findBelowMinimum()}.
 */
public interface StockItemQueryGateway {

    List<StockItem> findAll(StockItemStatus status, String name, int page, int size);

    long count(StockItemStatus status, String name);

    /**
     * Insumos <b>ativos</b> cujo saldo está abaixo do mínimo (alerta de reposição/ruptura).
     */
    List<StockItem> findBelowMinimum();
}
