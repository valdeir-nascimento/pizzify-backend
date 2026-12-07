package com.pizzify.product.domain.service;

import com.pizzify.product.domain.aggregate.CategoryId;
import com.pizzify.product.domain.enums.CatalogErrorCodes;
import com.pizzify.product.domain.gateway.ProductsInCategoryGateway;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

/**
 * Garante que uma categoria pode ser desativada: bloqueia enquanto houver produtos associados a ela
 * (DEACT-001). A liberação se dá reassociando os produtos a outra categoria.
 */
public class CategoryDeactivationService {

    private final ProductsInCategoryGateway productsInCategoryGateway;

    public CategoryDeactivationService(final ProductsInCategoryGateway productsInCategoryGateway) {
        this.productsInCategoryGateway = productsInCategoryGateway;
    }

    public void ensureDeactivatable(final CategoryId categoryId) {
        if (productsInCategoryGateway.existsByCategory(categoryId)) {
            throw DomainException.with(ErrorMessage.of(
                CatalogErrorCodes.CATEGORY_HAS_PRODUCTS,
                "Não é possível desativar uma categoria com produtos associados. Reassocie os produtos antes."));
        }
    }
}
