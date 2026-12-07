package com.pizzify.inventory.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(name = "order_consumption_item")
public class ConsumptionLineJpaEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_consumption_id", nullable = false)
    private OrderConsumptionJpaEntity orderConsumption;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(name = "stock_item_id")
    private UUID stockItemId;

    @Column(precision = 15, scale = 3)
    private BigDecimal quantity;

    @Column(nullable = false)
    private boolean ignored;

    public ConsumptionLineJpaEntity() {
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ConsumptionLineJpaEntity other)) {
            return false;
        }
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
