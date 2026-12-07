package com.pizzify.inventory.domain.gateway;

import com.pizzify.inventory.domain.aggregate.StockItem;
import com.pizzify.inventory.domain.aggregate.StockItemId;

import java.util.Optional;

public interface StockItemPersistenceGateway {

    StockItem save(StockItem stockItem);

    Optional<StockItem> findById(StockItemId id);

    boolean existsByName(String name);
}
