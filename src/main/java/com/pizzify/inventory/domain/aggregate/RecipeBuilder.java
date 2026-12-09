package com.pizzify.inventory.domain.aggregate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public final class RecipeBuilder {

    private RecipeId id;
    private UUID productId;
    private List<RecipeItem> items;

    RecipeBuilder() {
    }

    public RecipeBuilder id(final RecipeId id) {
        this.id = id;
        return this;
    }

    public RecipeBuilder productId(final UUID productId) {
        this.productId = productId;
        return this;
    }

    public RecipeBuilder items(final List<RecipeItem> items) {
        this.items = items;
        return this;
    }

    public Recipe build() {
        final List<RecipeItem> safeItems = items == null
            ? List.of()
            : Collections.unmodifiableList(new ArrayList<>(items));
        return new Recipe(id, productId, safeItems);
    }
}
