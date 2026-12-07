package com.pizzify.product.domain.service;

import com.pizzify.product.domain.aggregate.CategoryId;
import com.pizzify.product.domain.enums.CatalogErrorCodes;
import com.pizzify.product.domain.gateway.CategoryUniquenessGateway;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

public class CategoryUniquenessService {

    private static final String FIELD = "name";

    private final CategoryUniquenessGateway uniquenessGateway;

    public CategoryUniquenessService(final CategoryUniquenessGateway uniquenessGateway) {
        this.uniquenessGateway = uniquenessGateway;
    }

    public void ensureAvailable(final String name) {
        if (uniquenessGateway.existsByName(name)) {
            throw duplicated();
        }
    }

    public void ensureAvailableForOther(final String name, final CategoryId current) {
        if (uniquenessGateway.existsOtherByName(name, current)) {
            throw duplicated();
        }
    }

    private static DomainException duplicated() {
        return DomainException.with(ErrorMessage.of(
            CatalogErrorCodes.CATEGORY_NAME_DUPLICATED,
            "Já existe uma categoria com esse nome.",
            FIELD)
        );
    }
}
