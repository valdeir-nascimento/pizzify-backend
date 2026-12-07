package com.pizzify.promotion.application.create;

import com.pizzify.promotion.application.common.CouponResponse;
import com.pizzify.promotion.application.common.PromotionRefusals;
import com.pizzify.promotion.domain.aggregate.Coupon;
import com.pizzify.promotion.domain.gateway.CouponPersistenceGateway;
import com.pizzify.promotion.domain.service.CouponUniquenessService;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateCouponUseCaseImpl implements CreateCouponUseCase {

    private final CouponPersistenceGateway couponPersistence;
    private final CouponUniquenessService couponUniqueness;

    @Override
    @Transactional
    public Result<CouponResponse> execute(final CreateCouponCommand command) {
        final Notification notification = Notification.create();
        final Coupon coupon = notification.validate(() -> {
            final Coupon created = Coupon.create(
                command.code(),
                command.description(),
                command.discountType(),
                command.discountValue(),
                command.validFrom(),
                command.validUntil(),
                command.minimumOrderTotal(),
                command.usageLimit()
            );

            couponUniqueness.requireUniqueCode(created.getCode());

            return created;
        });

        if (notification.hasErrors()) {
            return Result.failure(PromotionRefusals.from(notification));
        }

        couponPersistence.save(coupon);
        return Result.success(CouponResponse.from(coupon));
    }
}
