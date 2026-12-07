package com.pizzify.product.domain.validator;

import com.pizzify.product.domain.aggregate.Product;
import com.pizzify.product.domain.enums.CatalogErrorCodes;
import com.pizzify.shared.domain.validation.ValidationHandler;
import com.pizzify.shared.domain.validation.Validator;

public class ProductValidator extends Validator {

    private static final int NAME_MIN = 2;
    private static final int NAME_MAX = 120;
    private static final int DESCRIPTION_MAX = 500;

    private final Product product;

    public ProductValidator(final Product product, final ValidationHandler handler) {
        super(handler);
        this.product = product;
    }

    @Override
    public void validate() {
        validateName();
        validateDescription();
        validateCategory();
    }

    private void validateName() {
        final String name = product.getName();
        if (name == null || name.isBlank()) {
            addError(CatalogErrorCodes.PRODUCT_NAME_REQUIRED, "Nome do produto é obrigatório.", "name");
            return;
        }
        final int length = name.trim().length();
        addErrorIf(
            length < NAME_MIN || length > NAME_MAX,
            CatalogErrorCodes.PRODUCT_NAME_LENGTH,
            "Nome do produto deve ter entre %d e %d caracteres.".formatted(NAME_MIN, NAME_MAX),
            "name"
        );
    }

    private void validateDescription() {
        final String description = product.getDescription();
        addErrorIf(
            description != null && description.length() > DESCRIPTION_MAX,
            CatalogErrorCodes.PRODUCT_DESCRIPTION_LENGTH,
            "Descrição do produto deve ter no máximo %d caracteres.".formatted(DESCRIPTION_MAX),
            "description"
        );
    }

    private void validateCategory() {
        addErrorIf(
            product.getCategoryId() == null,
            CatalogErrorCodes.PRODUCT_CATEGORY_REQUIRED,
            "Categoria do produto é obrigatória.",
            "categoryId"
        );
    }
}
