package com.pizzify.inventory.domain.validator;

import com.pizzify.inventory.domain.aggregate.StockItem;
import com.pizzify.inventory.domain.enums.InventoryErrorCodes;
import com.pizzify.shared.domain.validation.ValidationHandler;
import com.pizzify.shared.domain.validation.Validator;

/**
 * Regras cadastrais do insumo: nome presente/dentro do tamanho, unidade presente e quantidade mínima
 * informada. O sinal/escala do mínimo é garantido na construção ({@code StockItem.create}); aqui só se
 * confere a presença, para que uma recusa anterior não deixe o agregado passar vazio.
 */
public class StockItemValidator extends Validator {

    private static final int NAME_MIN = 1;
    private static final int NAME_MAX = 120;

    private final StockItem item;

    public StockItemValidator(final StockItem item, final ValidationHandler handler) {
        super(handler);
        this.item = item;
    }

    @Override
    public void validate() {
        validateName();
        validateUnit();
        validateMinimum();
    }

    private void validateName() {
        final String name = item.getName();
        if (name == null || name.isBlank()) {
            addError(InventoryErrorCodes.INVENTORY_ITEM_NAME_REQUIRED, "Nome do insumo é obrigatório.", "name");
            return;
        }
        final int length = name.trim().length();
        addErrorIf(
            length < NAME_MIN || length > NAME_MAX,
            InventoryErrorCodes.INVENTORY_ITEM_NAME_REQUIRED,
            "Nome do insumo deve ter entre %d e %d caracteres.".formatted(NAME_MIN, NAME_MAX),
            "name"
        );
    }

    private void validateUnit() {
        addErrorIf(
            item.getUnitOfMeasure() == null,
            InventoryErrorCodes.INVENTORY_ITEM_UNIT_REQUIRED,
            "Unidade de medida é obrigatória.",
            "unitOfMeasure"
        );
    }

    private void validateMinimum() {
        addErrorIf(
            item.getMinimumQuantity() == null,
            InventoryErrorCodes.INVENTORY_ITEM_MINIMUM_INVALID,
            "Quantidade mínima é obrigatória.",
            "minimumQuantity"
        );
    }
}
