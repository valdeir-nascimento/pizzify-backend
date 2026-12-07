package com.pizzify.order.application.place;

import java.util.UUID;

/**
 * Item solicitado no registro de um pedido: o produto e a quantidade.
 */
public record PlaceOrderItemCommand(UUID productId, int quantity) {
}
