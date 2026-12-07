package com.pizzify.promotion.application.apply;

import com.pizzify.promotion.application.common.ApplyCouponResponse;
import com.pizzify.promotion.application.common.PromotionRefusals;
import com.pizzify.promotion.domain.aggregate.Coupon;
import com.pizzify.promotion.domain.aggregate.CouponApplication;
import com.pizzify.promotion.domain.gateway.CouponApplicationGateway;
import com.pizzify.promotion.domain.gateway.CouponPersistenceGateway;
import com.pizzify.promotion.domain.service.CouponUniquenessService;
import com.pizzify.promotion.domain.service.OrderLookupService;
import com.pizzify.promotion.domain.valueobject.AppliedDiscount;
import com.pizzify.promotion.domain.valueobject.CouponCode;
import com.pizzify.promotion.domain.valueobject.Money;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ApplyCouponUseCaseImpl implements ApplyCouponUseCase {

    private final CouponPersistenceGateway couponPersistence;
    private final CouponApplicationGateway couponApplications;
    private final OrderLookupService orderLookupService;
    private final CouponUniquenessService couponUniqueness;

    @Override
    @Transactional
    public Result<ApplyCouponResponse> execute(final ApplyCouponCommand command) {
        final Optional<Coupon> found = couponPersistence.findByCode(CouponCode.of(command.code()));
        if (found.isEmpty()) {
            return Result.failure(PromotionRefusals.couponNotFound());
        }

        final Coupon coupon = found.get();

        final Notification notification = Notification.create();

        // A indisponibilidade técnica da ACL (dentro de resolveReceived) NÃO é DomainException, logo não
        // é capturada pelo notification.validate: propaga como exceção (PROMO-ACL-FAIL-001) e a transação
        // é revertida — nada é salvo e o uso não é incrementado.
        final CouponApplication application = notification.validate(() -> {
            final Money orderTotal = orderLookupService.resolveReceived(command.orderId());

            couponUniqueness.requireNoApplicationFor(command.orderId());

            final AppliedDiscount applied = coupon.applyTo(orderTotal, Instant.now());

            return CouponApplication.record(
                coupon.getId(),
                command.orderId(),
                orderTotal,
                applied.discountAmount(),
                applied.finalTotal(),
                Instant.now()
            );
        });

        if (notification.hasErrors()) {
            return Result.failure(PromotionRefusals.from(notification));
        }

        // Mesma transação: registra a aplicação (backstop de unicidade sob corrida no adapter) e
        // persiste o cupom com o uso incrementado.
        couponApplications.save(application);
        couponPersistence.save(coupon);
        return Result.success(ApplyCouponResponse.from(application, coupon.getCode().value()));
    }
}
