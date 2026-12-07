package com.pizzify.inventory.domain.gateway;

import com.pizzify.inventory.domain.aggregate.Recipe;

import java.util.Optional;
import java.util.UUID;

public interface RecipePersistenceGateway {

    Recipe save(Recipe recipe);

    Optional<Recipe> findByProductId(UUID productId);

    boolean existsByProductId(UUID productId);
}
