package com.pizzify.inventory.infrastructure.persistence.mapper;

import com.pizzify.inventory.domain.aggregate.StockItem;
import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.valueobject.Quantity;
import com.pizzify.inventory.infrastructure.persistence.entity.StockItemJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class StockItemPersistenceMapper {

    public StockItem from(final StockItemJpaEntity entity) {
        return StockItem.builder()
            .id(StockItemId.of(entity.getId()))
            .name(entity.getName())
            .unitOfMeasure(entity.getUnitOfMeasure())
            .currentQuantity(Quantity.ofTrusted(entity.getCurrentQuantity()))
            .minimumQuantity(Quantity.ofTrusted(entity.getMinimumQuantity()))
            .status(entity.getStatus())
            .createdAt(entity.getCreatedAt())
            .updatedAt(entity.getUpdatedAt())
            .build();
    }

    public void apply(final StockItem item, final StockItemJpaEntity entity) {
        entity.setId(item.getId().getValue());
        entity.setName(item.getName());
        entity.setUnitOfMeasure(item.getUnitOfMeasure());
        entity.setCurrentQuantity(item.getCurrentQuantity().amount());
        entity.setMinimumQuantity(item.getMinimumQuantity().amount());
        entity.setStatus(item.getStatus());
        entity.setCreatedAt(item.getCreatedAt());
        entity.setUpdatedAt(item.getUpdatedAt());
    }
}
