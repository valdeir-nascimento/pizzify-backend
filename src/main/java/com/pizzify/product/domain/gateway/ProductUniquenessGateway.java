package com.pizzify.product.domain.gateway;

import com.pizzify.product.domain.aggregate.CategoryId;
import com.pizzify.product.domain.aggregate.ProductId;

public interface ProductUniquenessGateway {

    boolean existsByNameAndCategory(String name, CategoryId categoryId);

    boolean existsOtherByNameAndCategory(String name, CategoryId categoryId, ProductId excludeId);
}
