package com.pizzify.order.domain.aggregate;

import com.pizzify.order.domain.valueobject.Money;
import com.pizzify.shared.domain.common.Entity;
import com.pizzify.shared.domain.validation.ValidationHandler;

import java.util.UUID;

public final class OrderItem extends Entity<OrderItemId> {

    private final UUID productId;
    private final String productName;
    private final Money unitPrice;
    private final int quantity;
    private final Money subtotal;

    OrderItem(
        final OrderItemId id,
        final UUID productId,
        final String productName,
        final Money unitPrice,
        final int quantity,
        final Money subtotal
    ) {
        super(id);
        this.productId = productId;
        this.productName = productName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.subtotal = subtotal;
    }

    /**
     * Cria um item novo, calculando o subtotal a partir do preço unitário e da quantidade.
     */
    public static OrderItem of(final UUID productId, final String productName, final Money unitPrice, final int quantity) {
        return new OrderItem(OrderItemId.newId(), productId, productName, unitPrice, quantity, unitPrice.multiply(quantity));
    }

    /**
     * Ponto único de montagem da entidade, via {@link OrderItemBuilder}. O {@code build()} reconstitui
     * um item já persistido, sem recalcular nem validar. Obtido via {@link #builder()}.
     */
    public static OrderItemBuilder builder() {
        return new OrderItemBuilder();
    }

    /**
     * As regras do item (quantidade ≥ 1) são verificadas pelo {@code OrderValidator} no nível do
     * agregado, para acumular as violações de todos os itens numa única recusa.
     */
    @Override
    public void validate(final ValidationHandler handler) {
        // Sem regras locais: validação centralizada no OrderValidator (acumulação por pedido).
    }

    public UUID getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public Money getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public Money getSubtotal() {
        return subtotal;
    }
}
