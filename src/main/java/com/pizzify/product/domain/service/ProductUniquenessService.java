package com.pizzify.product.domain.service;

import com.pizzify.product.domain.aggregate.CategoryId;
import com.pizzify.product.domain.aggregate.ProductId;
import com.pizzify.product.domain.enums.CatalogErrorCodes;
import com.pizzify.product.domain.gateway.ProductUniquenessGateway;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

/**
 * Garante a unicidade do nome do produto (case-insensitive) dentro de uma mesma categoria (UNIQ-001).
 */
public class ProductUniquenessService {

    private static final String FIELD = "name";

    private final ProductUniquenessGateway uniquenessGateway;

    public ProductUniquenessService(final ProductUniquenessGateway uniquenessGateway) {
        this.uniquenessGateway = uniquenessGateway;
    }

    public void ensureAvailable(final String name, final CategoryId categoryId) {
        if (uniquenessGateway.existsByNameAndCategory(name, categoryId)) {
            throw duplicated();
        }
    }

    public void ensureAvailableForOther(final String name, final CategoryId categoryId, final ProductId current) {
        if (uniquenessGateway.existsOtherByNameAndCategory(name, categoryId, current)) {
            throw duplicated();
        }
    }

    private static DomainException duplicated() {
        return DomainException.with(ErrorMessage.of(
            CatalogErrorCodes.PRODUCT_NAME_DUPLICATED, "Já existe um produto com esse nome nesta categoria.", FIELD));
    }
}
