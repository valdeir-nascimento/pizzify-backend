package com.pizzify.inventory.infrastructure.persistence.adapter;

import com.pizzify.inventory.domain.aggregate.Recipe;
import com.pizzify.inventory.domain.gateway.RecipePersistenceGateway;
import com.pizzify.inventory.infrastructure.persistence.entity.RecipeJpaEntity;
import com.pizzify.inventory.infrastructure.persistence.mapper.RecipePersistenceMapper;
import com.pizzify.inventory.infrastructure.persistence.repository.RecipeJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class RecipeRepositoryAdapter implements RecipePersistenceGateway {

    private final RecipeJpaRepository recipeJpaRepository;
    private final RecipePersistenceMapper mapper;

    @Override
    public Recipe save(final Recipe recipe) {
        final RecipeJpaEntity entity = recipeJpaRepository.findByProductId(recipe.getProductId())
            .orElseGet(RecipeJpaEntity::new);
        mapper.apply(recipe, entity);
        recipeJpaRepository.save(entity);
        return recipe;
    }

    @Override
    public Optional<Recipe> findByProductId(final UUID productId) {
        return recipeJpaRepository.findByProductId(productId).map(mapper::from);
    }

    @Override
    public boolean existsByProductId(final UUID productId) {
        return recipeJpaRepository.existsByProductId(productId);
    }
}
