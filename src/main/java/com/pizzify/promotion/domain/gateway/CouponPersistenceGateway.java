package com.pizzify.promotion.domain.gateway;

import com.pizzify.promotion.domain.aggregate.Coupon;
import com.pizzify.promotion.domain.aggregate.CouponId;
import com.pizzify.promotion.domain.valueobject.CouponCode;

import java.util.Optional;

public interface CouponPersistenceGateway {
    Coupon save(Coupon coupon);

    Optional<Coupon> findById(CouponId id);

    Optional<Coupon> findByCode(CouponCode code);

    boolean existsByCode(CouponCode code);
}
