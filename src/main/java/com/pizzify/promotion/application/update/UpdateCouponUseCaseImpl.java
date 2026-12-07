package com.pizzify.promotion.application.update;

import com.pizzify.promotion.application.common.CouponResponse;
import com.pizzify.promotion.application.common.PromotionRefusals;
import com.pizzify.promotion.domain.aggregate.Coupon;
import com.pizzify.promotion.domain.aggregate.CouponId;
import com.pizzify.promotion.domain.gateway.CouponPersistenceGateway;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UpdateCouponUseCaseImpl implements UpdateCouponUseCase {

    private final CouponPersistenceGateway couponPersistence;

    @Override
    @Transactional
    public Result<CouponResponse> execute(final UpdateCouponCommand command) {
        final Optional<Coupon> found = couponPersistence.findById(CouponId.of(command.id()));
        if (found.isEmpty()) {
            return Result.failure(PromotionRefusals.couponNotFound());
        }

        final Coupon coupon = found.get();
        final Notification notification = Notification.create();

        notification.validate(() -> {
            coupon.update(
                command.description(),
                command.discountType(),
                command.discountValue(),
                command.validFrom(),
                command.validUntil(),
                command.minimumOrderTotal(),
                command.usageLimit()
            );
            return coupon;
        });

        if (notification.hasErrors()) {
            return Result.failure(PromotionRefusals.from(notification));
        }

        couponPersistence.save(coupon);
        return Result.success(CouponResponse.from(coupon));
    }
}
