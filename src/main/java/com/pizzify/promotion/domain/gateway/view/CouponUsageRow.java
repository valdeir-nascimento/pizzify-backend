package com.pizzify.promotion.domain.gateway.view;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Projeção de leitura de uma aplicação de cupom, enriquecida com o código do cupom (join com
 * {@code coupon}). Usada apenas pela porta pública publicada ao contexto {@code reporting} (008) —
 * não é um agregado do domínio Promoções, apenas uma linha de consulta.
 *
 * @param orderId        pedido ao qual o cupom foi aplicado
 * @param couponCode     código do cupom aplicado
 * @param discountAmount valor do desconto concedido
 * @param appliedAt      instante da aplicação
 */
public record CouponUsageRow(
    UUID orderId,
    String couponCode,
    BigDecimal discountAmount,
    Instant appliedAt
) {
}
