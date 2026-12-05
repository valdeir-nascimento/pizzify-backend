package com.pizzify.order.domain.service;

import com.pizzify.order.domain.gateway.view.AddressView;

import java.util.List;

/**
 * Cliente ativo já resolvido pela ACL: contato para snapshot e os endereços entre os quais a entrega
 * pode ser escolhida.
 */
public record ResolvedCustomer(String name, String phone, List<AddressView> addresses) {
}
