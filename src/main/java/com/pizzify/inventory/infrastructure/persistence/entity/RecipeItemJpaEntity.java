package com.pizzify.inventory.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Setter
@Getter
@Entity
@Table(
    name = "recipe_item",
    uniqueConstraints = @UniqueConstraint(name = "ux_recipe_item", columnNames = {"recipe_id", "stock_item_id"}))
public class RecipeItemJpaEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipe_id", nullable = false)
    private RecipeJpaEntity recipe;

    @Column(name = "stock_item_id", nullable = false)
    private UUID stockItemId;

    @Column(name = "quantity_per_unit", nullable = false, precision = 15, scale = 3)
    private BigDecimal quantityPerUnit;

    public RecipeItemJpaEntity() {
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RecipeItemJpaEntity other)) {
            return false;
        }
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
