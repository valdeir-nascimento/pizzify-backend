package com.pizzify.promotion.application.retrieve.get;

import com.pizzify.promotion.application.common.CouponResponse;
import com.pizzify.promotion.application.common.PromotionRefusals;
import com.pizzify.promotion.domain.gateway.CouponPersistenceGateway;
import com.pizzify.promotion.domain.valueobject.CouponCode;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetCouponByCodeUseCaseImpl implements GetCouponByCodeUseCase {

    private final CouponPersistenceGateway couponPersistence;

    @Override
    @Transactional(readOnly = true)
    public Result<CouponResponse> execute(final GetCouponByCodeQuery query) {
        return couponPersistence.findByCode(CouponCode.of(query.code()))
            .map(coupon -> Result.success(CouponResponse.from(coupon)))
            .orElseGet(() -> Result.failure(PromotionRefusals.couponNotFound()));
    }
}
