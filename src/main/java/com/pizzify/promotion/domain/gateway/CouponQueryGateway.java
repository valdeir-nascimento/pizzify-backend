package com.pizzify.promotion.domain.gateway;

import com.pizzify.promotion.domain.aggregate.Coupon;
import com.pizzify.promotion.domain.enums.CouponState;
import com.pizzify.promotion.domain.enums.CouponValidity;

import java.util.List;

/**
 * Consulta de leitura de cupons com filtros opcionais por estado ({@link CouponState}) e vigência
 * ({@link CouponValidity}) — {@code null} significa "sem filtro" (PROMO-FILTER-001). A vigência é
 * derivada da janela de validade confrontada com o instante atual, resolvida no adapter.
 */
public interface CouponQueryGateway {

    List<Coupon> list(CouponState state, CouponValidity validity, int page, int size);

    long count(CouponState state, CouponValidity validity);
}
