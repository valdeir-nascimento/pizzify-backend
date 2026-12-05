package com.pizzify.order.domain.gateway.view;

import java.util.List;

/**
 * Projeção do cliente trazida pela ACL para o registro do pedido: se está ativo, o contato (nome e
 * telefone) para snapshot e os endereços entre os quais a entrega pode ser escolhida.
 */
public record CustomerView(
    boolean active,
    String name,
    String phone,
    List<AddressView> addresses) {
}
