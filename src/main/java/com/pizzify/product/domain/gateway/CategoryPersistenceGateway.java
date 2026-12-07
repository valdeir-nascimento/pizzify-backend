package com.pizzify.product.domain.gateway;

import com.pizzify.product.domain.aggregate.Category;
import com.pizzify.product.domain.aggregate.CategoryId;

import java.util.Optional;

public interface CategoryPersistenceGateway {

    Category save(Category category);

    Optional<Category> findById(CategoryId id);
}
