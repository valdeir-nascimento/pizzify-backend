package com.pizzify.product.infrastructure.persistence.mapper;

import com.pizzify.product.domain.aggregate.Category;
import com.pizzify.product.domain.aggregate.CategoryId;
import com.pizzify.product.infrastructure.persistence.entity.CategoryJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class CategoryPersistenceMapper {

    public Category from(final CategoryJpaEntity entity) {
        return Category.builder()
            .id(CategoryId.of(entity.getId()))
            .name(entity.getName())
            .status(entity.getStatus())
            .createdAt(entity.getCreatedAt())
            .updatedAt(entity.getUpdatedAt())
            .build();
    }

    public void apply(final Category category, final CategoryJpaEntity entity) {
        entity.setId(category.getId().getValue());
        entity.setName(category.getName());
        entity.setStatus(category.getStatus());
        entity.setCreatedAt(category.getCreatedAt());
        entity.setUpdatedAt(category.getUpdatedAt());
    }
}
