package com.pizzify.payment.domain.gateway;

import com.pizzify.payment.domain.valueobject.Money;

import java.util.Optional;
import java.util.UUID;

/**
 * Porta ACL de leitura do desconto de cupom aplicado a um pedido (contexto {@code promotion}, 007).
 * Implementada na infraestrutura ({@code CouponDiscountAdapter} → {@code PromotionLookupFacade}). Vazio
 * quando o pedido não tem cupom (desconto 0).
 */
public interface CouponDiscountGateway {

    Optional<Money> discountFor(UUID orderId);
}
