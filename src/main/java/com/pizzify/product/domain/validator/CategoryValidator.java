package com.pizzify.product.domain.validator;

import com.pizzify.product.domain.aggregate.Category;
import com.pizzify.product.domain.enums.CatalogErrorCodes;
import com.pizzify.shared.domain.validation.ValidationHandler;
import com.pizzify.shared.domain.validation.Validator;

public class CategoryValidator extends Validator {

    private static final int NAME_MIN = 2;
    private static final int NAME_MAX = 60;

    private final Category category;

    public CategoryValidator(final Category category, final ValidationHandler handler) {
        super(handler);
        this.category = category;
    }

    @Override
    public void validate() {
        validateName();
    }

    private void validateName() {
        final String name = category.getName();
        if (name == null || name.isBlank()) {
            addError(CatalogErrorCodes.CATEGORY_NAME_REQUIRED, "Nome da categoria é obrigatório.", "name");
            return;
        }
        final int length = name.trim().length();
        addErrorIf(
            length < NAME_MIN || length > NAME_MAX,
            CatalogErrorCodes.CATEGORY_NAME_LENGTH,
            "Nome da categoria deve ter entre %d e %d caracteres.".formatted(NAME_MIN, NAME_MAX),
            "name"
        );
    }
}
