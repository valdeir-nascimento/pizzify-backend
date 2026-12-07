package com.pizzify.product.domain.service;

import com.pizzify.product.domain.aggregate.CategoryId;
import com.pizzify.product.domain.enums.CatalogErrorCodes;
import com.pizzify.product.domain.enums.CategoryStatus;
import com.pizzify.product.domain.gateway.CategoryStateGateway;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

import java.util.Optional;

/**
 * Garante que um produto só se associa a uma categoria existente e ativa (ASSOC-001). A inexistência
 * e a inatividade são indistinguíveis para o cliente da API: ambas recusam com {@code product.category.invalid}.
 */
public class CategoryUsabilityService {

    private static final String FIELD = "categoryId";

    private final CategoryStateGateway categoryStateGateway;

    public CategoryUsabilityService(final CategoryStateGateway categoryStateGateway) {
        this.categoryStateGateway = categoryStateGateway;
    }

    public void ensureUsable(final CategoryId categoryId) {
        final Optional<CategoryStatus> status = categoryStateGateway.findStatusById(categoryId);
        if (status.isEmpty() || status.get() != CategoryStatus.ACTIVE) {
            throw DomainException.with(ErrorMessage.of(
                CatalogErrorCodes.PRODUCT_CATEGORY_INVALID, "Categoria inexistente ou inativa.", FIELD));
        }
    }
}
