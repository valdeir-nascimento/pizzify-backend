package com.pizzify.inventory.infrastructure.persistence.mapper;

import com.pizzify.inventory.domain.aggregate.StockItem;
import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.valueobject.Quantity;
import com.pizzify.inventory.infrastructure.persistence.entity.StockItemJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class StockItemPersistenceMapper {

    public StockItem from(final StockItemJpaEntity entity) {
        return StockItem.reconstitute(
            StockItemId.of(entity.getId()),
            entity.getName(),
            entity.getUnitOfMeasure(),
            Quantity.ofTrusted(entity.getCurrentQuantity()),
            Quantity.ofTrusted(entity.getMinimumQuantity()),
            entity.getStatus(),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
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
