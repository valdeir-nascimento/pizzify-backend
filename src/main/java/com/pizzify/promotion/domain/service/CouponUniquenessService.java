package com.pizzify.promotion.domain.service;

import com.pizzify.promotion.domain.enums.PromotionErrorCodes;
import com.pizzify.promotion.domain.gateway.CouponApplicationGateway;
import com.pizzify.promotion.domain.gateway.CouponPersistenceGateway;
import com.pizzify.promotion.domain.valueobject.CouponCode;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

import java.util.UUID;

/**
 * Garante as unicidades do contexto Promoções:
 *
 * <ul>
 *   <li>o <b>código</b> do cupom é único (forma normalizada) — PROMO-CODE-001;</li>
 *   <li>há <b>no máximo uma aplicação por pedido</b> — pré-checagem do caminho normal; sob corrida,
 *       o índice único {@code order_id} é o backstop no adapter (PROMO-CONC-001).</li>
 * </ul>
 */
public class CouponUniquenessService {

    private final CouponPersistenceGateway couponPersistence;
    private final CouponApplicationGateway couponApplications;

    public CouponUniquenessService(
        final CouponPersistenceGateway couponPersistence,
        final CouponApplicationGateway couponApplications
    ) {
        this.couponPersistence = couponPersistence;
        this.couponApplications = couponApplications;
    }

    public void requireUniqueCode(final CouponCode code) {
        if (couponPersistence.existsByCode(code)) {
            throw DomainException.with(ErrorMessage.of(
                PromotionErrorCodes.COUPON_CODE_ALREADY_EXISTS, "Já existe um cupom com esse código.", "code"));
        }
    }

    public void requireNoApplicationFor(final UUID orderId) {
        if (couponApplications.existsByOrderId(orderId)) {
            throw DomainException.with(ErrorMessage.of(
                PromotionErrorCodes.COUPON_APPLICATION_DUPLICATE, "Este pedido já tem um cupom aplicado.", null));
        }
    }
}
