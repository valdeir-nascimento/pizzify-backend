package com.pizzify.product.infrastructure.persistence.adapter;

import com.pizzify.product.domain.aggregate.CategoryId;
import com.pizzify.product.domain.gateway.ProductsInCategoryGateway;
import com.pizzify.product.infrastructure.persistence.repository.CategoryJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Adapter que verifica a existência de produtos associados a uma categoria
 * (porta {@link ProductsInCategoryGateway}), usado para bloquear a desativação.
 */
@Repository
@RequiredArgsConstructor
public class ProductsInCategoryAdapter implements ProductsInCategoryGateway {

    private final CategoryJpaRepository categoryJpaRepository;

    @Override
    public boolean existsByCategory(CategoryId categoryId) {
        return categoryJpaRepository.existsProductInCategory(categoryId.getValue());
    }
}
