package com.pizzify.inventory.domain.service;

import com.pizzify.inventory.domain.enums.InventoryErrorCodes;
import com.pizzify.inventory.domain.gateway.StockItemPersistenceGateway;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

/**
 * Garante a invariante "nome de insumo único": recusa quando já existe insumo com o mesmo
 * nome. Rede de segurança adicional é o índice único {@code ux_stock_item_name}.
 */
public class StockItemUniquenessService {

    private final StockItemPersistenceGateway persistence;

    public StockItemUniquenessService(final StockItemPersistenceGateway persistence) {
        this.persistence = persistence;
    }

    /**
     * @throws DomainException quando já existe insumo com esse nome ({@code inventory.item.name.duplicate}).
     */
    public void requireNameAvailable(final String name) {
        if (persistence.existsByName(name)) {
            throw DomainException.with(ErrorMessage.of(
                InventoryErrorCodes.INVENTORY_ITEM_NAME_DUPLICATE,
                "Já existe um insumo com esse nome.",
                "name")
            );
        }
    }
}
