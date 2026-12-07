package com.pizzify.product.domain.gateway;

import com.pizzify.product.domain.aggregate.Category;
import com.pizzify.product.domain.enums.CategoryStatus;

import java.util.List;

public interface CategoryQueryGateway {

    List<Category> findAll(CategoryStatus status, int page, int size);

    long count(CategoryStatus status);
}
