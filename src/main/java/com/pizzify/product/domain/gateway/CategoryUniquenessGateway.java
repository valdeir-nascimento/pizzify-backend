package com.pizzify.product.domain.gateway;

import com.pizzify.product.domain.aggregate.CategoryId;

public interface CategoryUniquenessGateway {
    boolean existsByName(String name);

    boolean existsOtherByName(String name, CategoryId excludeId);
}
