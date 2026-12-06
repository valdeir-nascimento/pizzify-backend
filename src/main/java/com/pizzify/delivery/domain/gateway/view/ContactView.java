package com.pizzify.delivery.domain.gateway.view;

/**
 * Projeção de leitura do contato do cliente do pedido (nome, telefone), traduzida pela ACL a partir do
 * {@code order}. Tipo próprio do {@code delivery} (framework-free).
 */
public record ContactView(String name, String phone) {
}
