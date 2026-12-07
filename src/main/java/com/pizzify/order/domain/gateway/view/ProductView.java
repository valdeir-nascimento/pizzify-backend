package com.pizzify.order.domain.gateway.view;

import java.math.BigDecimal;

/**
 * Projeção de um produto do catálogo trazida pela ACL: se está disponível, e o nome e o preço
 * unitário para snapshot no item do pedido.
 */
public record ProductView(
    boolean available,
    String name,
    BigDecimal unitPrice) {
}
