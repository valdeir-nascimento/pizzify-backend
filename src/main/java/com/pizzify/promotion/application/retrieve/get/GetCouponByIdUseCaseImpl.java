package com.pizzify.promotion.application.retrieve.get;

import com.pizzify.promotion.application.common.CouponResponse;
import com.pizzify.promotion.application.common.PromotionRefusals;
import com.pizzify.promotion.domain.aggregate.CouponId;
import com.pizzify.promotion.domain.gateway.CouponPersistenceGateway;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetCouponByIdUseCaseImpl implements GetCouponByIdUseCase {

    private final CouponPersistenceGateway couponPersistence;

    @Override
    @Transactional(readOnly = true)
    public Result<CouponResponse> execute(final GetCouponByIdQuery query) {
        return couponPersistence.findById(CouponId.of(query.id()))
            .map(coupon -> Result.success(CouponResponse.from(coupon)))
            .orElseGet(() -> Result.failure(PromotionRefusals.couponNotFound()));
    }
}
