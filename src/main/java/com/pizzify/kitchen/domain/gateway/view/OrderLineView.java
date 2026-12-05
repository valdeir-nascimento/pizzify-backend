package com.pizzify.kitchen.domain.gateway.view;

import java.util.UUID;

/**
 * Linha do pedido trazida pela ACL para o snapshot da comanda: o produto, seu nome e a quantidade.
 * Sem preço/subtotal (irrelevantes para produzir).
 */
public record OrderLineView(UUID productId, String productName, int quantity) {
}
