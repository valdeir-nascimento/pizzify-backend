package com.pizzify.payment.domain.gateway.view;

import com.pizzify.payment.domain.valueobject.Money;

/**
 * Projeção de leitura do pedido para o registro do pagamento: o {@code total} (para compor o valor
 * líquido) e o {@code status} (para checar que o pedido não está cancelado). Tipo próprio do
 * {@code payment}, traduzido pela ACL do {@code order.application} (PAY-INTEG-001); {@code status} é o
 * {@code OrderStatus.name()} do pedido e {@code total} vem de {@code OrderResponse.total} via
 * {@code Money.ofTrusted}.
 *
 * @param orderId pedido lido
 * @param total   total do pedido (bruto, antes do desconto de cupom)
 * @param status  nome do status do pedido
 */
public record OrderView(java.util.UUID orderId, Money total, String status) {
}
