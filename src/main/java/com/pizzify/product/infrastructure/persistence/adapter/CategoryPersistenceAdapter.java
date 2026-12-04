package com.pizzify.product.infrastructure.persistence.adapter;

import com.pizzify.product.domain.aggregate.Category;
import com.pizzify.product.domain.aggregate.CategoryId;
import com.pizzify.product.domain.gateway.CategoryPersistenceGateway;
import com.pizzify.product.infrastructure.persistence.entity.CategoryJpaEntity;
import com.pizzify.product.infrastructure.persistence.mapper.CategoryPersistenceMapper;
import com.pizzify.product.infrastructure.persistence.repository.CategoryJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CategoryPersistenceAdapter implements CategoryPersistenceGateway {

    private final CategoryJpaRepository categoryJpaRepository;
    private final CategoryPersistenceMapper mapper;

    @Override
    public Category save(Category category) {
        final CategoryJpaEntity entity;
        if (category.isNew()) {
            entity = new CategoryJpaEntity();
        } else {
            entity = categoryJpaRepository.findById(category.getId().getValue())
                .orElseGet(CategoryJpaEntity::new);
        }
        mapper.apply(category, entity);
        categoryJpaRepository.save(entity);
        return category;
    }

    @Override
    public Optional<Category> findById(CategoryId id) {
        return categoryJpaRepository.findById(id.getValue()).map(mapper::from);
    }
}
