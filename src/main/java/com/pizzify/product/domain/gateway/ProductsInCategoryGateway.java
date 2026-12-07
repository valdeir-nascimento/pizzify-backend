package com.pizzify.product.domain.gateway;

import com.pizzify.product.domain.aggregate.CategoryId;

public interface ProductsInCategoryGateway {
    boolean existsByCategory(CategoryId categoryId);
}
