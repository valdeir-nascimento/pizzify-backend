package com.pizzify.delivery.domain.gateway.view;

/**
 * Projeção de leitura do endereço de entrega do pedido, traduzida pela ACL a partir do {@code order}.
 * Tipo próprio do {@code delivery} (framework-free), sem acoplar ao contexto de Pedidos.
 */
public record AddressView(
    String street,
    String number,
    String complement,
    String district,
    String city,
    String state,
    String zipCode
) {
}
