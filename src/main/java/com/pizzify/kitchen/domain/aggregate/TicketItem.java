package com.pizzify.kitchen.domain.aggregate;

import com.pizzify.shared.domain.common.Entity;
import com.pizzify.shared.domain.validation.ValidationHandler;

import java.util.UUID;

public final class TicketItem extends Entity<TicketItemId> {

    private final UUID productId;
    private final String productName;
    private final int quantity;

    private TicketItem(final TicketItemId id, final UUID productId, final String productName, final int quantity) {
        super(id);
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
    }

    /**
     * Cria um item novo a partir do snapshot do pedido.
     */
    public static TicketItem of(final UUID productId, final String productName, final int quantity) {
        return new TicketItem(TicketItemId.newId(), productId, productName, quantity);
    }

    /**
     * Reconstitui um item já persistido, sem validar.
     */
    public static TicketItem reconstitute(final TicketItemId id, final UUID productId, final String productName, final int quantity) {
        return new TicketItem(id, productId, productName, quantity);
    }

    /**
     * As regras do item (quantidade ≥ 1) são verificadas pelo {@code KitchenTicketValidator} no nível
     * do agregado, para acumular as violações de todos os itens numa única recusa.
     */
    @Override
    public void validate(final ValidationHandler handler) {
        // Sem regras locais: validação centralizada no KitchenTicketValidator (acumulação por comanda).
    }

    public UUID getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }
}
