package com.pizzify.promotion.application.common;

import com.pizzify.promotion.domain.gateway.view.CouponUsageRow;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * View publicada ao contexto {@code reporting} (008) de uma aplicação de cupom no período, com o
 * código do cupom já resolvido. Contrato estreito e agnóstico de consumidor — não expõe o agregado
 * {@code CouponApplication} nem IDs internos do cupom.
 *
 * @param orderId        pedido ao qual o cupom foi aplicado
 * @param couponCode     código do cupom aplicado
 * @param discountAmount valor do desconto concedido
 * @param appliedAt      instante da aplicação
 */
public record CouponApplicationView(
    UUID orderId,
    String couponCode,
    BigDecimal discountAmount,
    Instant appliedAt
) {

    public static CouponApplicationView from(final CouponUsageRow row) {
        return new CouponApplicationView(
            row.orderId(),
            row.couponCode(),
            row.discountAmount(),
            row.appliedAt());
    }
}
