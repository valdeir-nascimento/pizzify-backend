package com.pizzify.delivery.domain.gateway.view;

/**
 * Projeção de leitura do pedido para o registro da entrega: status e tipo (para validar a pré-condição) e
 * o snapshot de endereço + contato (para copiar). Tipo próprio do {@code delivery}, traduzido pela ACL do
 * {@code order.application} (DEL-INTEG-001/002).
 */
public record OrderView(
    String status,
    String deliveryType,
    AddressView address,
    ContactView contact
) {
}
