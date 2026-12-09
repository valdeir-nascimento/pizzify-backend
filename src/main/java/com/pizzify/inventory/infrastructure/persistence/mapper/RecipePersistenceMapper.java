package com.pizzify.inventory.infrastructure.persistence.mapper;

import com.pizzify.inventory.domain.aggregate.Recipe;
import com.pizzify.inventory.domain.aggregate.RecipeId;
import com.pizzify.inventory.domain.aggregate.RecipeItem;
import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.valueobject.Quantity;
import com.pizzify.inventory.infrastructure.persistence.entity.RecipeItemJpaEntity;
import com.pizzify.inventory.infrastructure.persistence.entity.RecipeJpaEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class RecipePersistenceMapper {

    public Recipe from(final RecipeJpaEntity entity) {
        final List<RecipeItem> items = entity.getItems().stream()
            .map(it -> RecipeItem.of(StockItemId.of(it.getStockItemId()), Quantity.ofTrusted(it.getQuantityPerUnit())))
            .toList();
        return Recipe.builder()
            .id(RecipeId.of(entity.getId()))
            .productId(entity.getProductId())
            .items(items)
            .build();
    }

    public void apply(final Recipe recipe, final RecipeJpaEntity entity) {
        entity.setId(recipe.getId().getValue());
        entity.setProductId(recipe.getProductId());

        entity.getItems().clear();
        for (final RecipeItem item : recipe.getItems()) {
            final RecipeItemJpaEntity child = new RecipeItemJpaEntity();
            child.setId(UUID.randomUUID());
            child.setRecipe(entity);
            child.setStockItemId(item.getStockItemId().getValue());
            child.setQuantityPerUnit(item.getQuantityPerUnit().amount());
            entity.getItems().add(child);
        }
    }
}
