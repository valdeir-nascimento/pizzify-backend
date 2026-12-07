package com.pizzify.promotion.domain.gateway;

import com.pizzify.promotion.domain.aggregate.CouponApplication;

import java.util.UUID;

/**
 * Porta de persistência do agregado {@link CouponApplication}. A unicidade por pedido é pré-checada
 * por {@link #existsByOrderId(UUID)} e garantida, sob concorrência, pelo índice único {@code order_id}
 * no adapter (PROMO-CONC-001).
 */
public interface CouponApplicationGateway {

    CouponApplication save(CouponApplication application);

    boolean existsByOrderId(UUID orderId);
}
