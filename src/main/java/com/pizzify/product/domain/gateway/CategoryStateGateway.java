package com.pizzify.product.domain.gateway;

import com.pizzify.product.domain.aggregate.CategoryId;
import com.pizzify.product.domain.enums.CategoryStatus;

import java.util.Optional;

public interface CategoryStateGateway {
    Optional<CategoryStatus> findStatusById(CategoryId id);
}
