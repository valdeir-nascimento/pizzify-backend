package com.pizzify.inventory.infrastructure.persistence.mapper;

import com.pizzify.inventory.domain.aggregate.ConsumptionLine;
import com.pizzify.inventory.domain.aggregate.OrderConsumption;
import com.pizzify.inventory.domain.aggregate.OrderConsumptionId;
import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.valueobject.Quantity;
import com.pizzify.inventory.infrastructure.persistence.entity.ConsumptionLineJpaEntity;
import com.pizzify.inventory.infrastructure.persistence.entity.OrderConsumptionJpaEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class OrderConsumptionPersistenceMapper {

    public OrderConsumption from(final OrderConsumptionJpaEntity entity) {
        final List<ConsumptionLine> lines = entity.getLines().stream()
            .map(this::lineFrom)
            .toList();
        return OrderConsumption.builder()
            .id(OrderConsumptionId.of(entity.getId()))
            .orderId(entity.getOrderId())
            .lines(lines)
            .consumedAt(entity.getConsumedAt())
            .build();
    }

    private ConsumptionLine lineFrom(final ConsumptionLineJpaEntity entity) {
        if (entity.isIgnored()) {
            return ConsumptionLine.ignored(entity.getProductId());
        }
        return ConsumptionLine.consumed(
            entity.getProductId(),
            StockItemId.of(entity.getStockItemId()),
            Quantity.ofTrusted(entity.getQuantity()));
    }

    public void apply(final OrderConsumption consumption, final OrderConsumptionJpaEntity entity) {
        entity.setId(consumption.getId().getValue());
        entity.setOrderId(consumption.getOrderId());
        entity.setConsumedAt(consumption.getConsumedAt());

        entity.getLines().clear();
        for (final ConsumptionLine line : consumption.getLines()) {
            final ConsumptionLineJpaEntity child = new ConsumptionLineJpaEntity();
            child.setId(UUID.randomUUID());
            child.setOrderConsumption(entity);
            child.setProductId(line.getProductId());
            child.setIgnored(line.isIgnored());
            child.setStockItemId(line.getStockItemId() == null ? null : line.getStockItemId().getValue());
            child.setQuantity(line.getQuantity() == null ? null : line.getQuantity().amount());
            entity.getLines().add(child);
        }
    }
}
