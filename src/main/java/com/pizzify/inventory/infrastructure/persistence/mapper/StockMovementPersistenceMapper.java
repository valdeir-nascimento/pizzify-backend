package com.pizzify.inventory.infrastructure.persistence.mapper;

import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.aggregate.StockMovement;
import com.pizzify.inventory.domain.aggregate.StockMovementId;
import com.pizzify.inventory.domain.valueobject.Quantity;
import com.pizzify.inventory.infrastructure.persistence.entity.StockMovementJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class StockMovementPersistenceMapper {

    public StockMovement from(final StockMovementJpaEntity entity) {
        return StockMovement.builder()
            .id(StockMovementId.of(entity.getId()))
            .stockItemId(StockItemId.of(entity.getStockItemId()))
            .type(entity.getType())
            .quantity(Quantity.ofTrusted(entity.getQuantity()))
            .reason(entity.getReason())
            .orderId(entity.getOrderId())
            .productId(entity.getProductId())
            .occurredAt(entity.getOccurredAt())
            .build();
    }

    public void apply(final StockMovement movement, final StockMovementJpaEntity entity) {
        entity.setId(movement.getId().getValue());
        entity.setStockItemId(movement.getStockItemId().getValue());
        entity.setType(movement.getType());
        entity.setQuantity(movement.getQuantity().amount());
        entity.setReason(movement.getReason());
        entity.setOrderId(movement.getOrderId());
        entity.setProductId(movement.getProductId());
        entity.setOccurredAt(movement.getOccurredAt());
    }
}
