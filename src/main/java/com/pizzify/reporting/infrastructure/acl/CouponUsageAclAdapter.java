package com.pizzify.reporting.infrastructure.acl;

import com.pizzify.promotion.application.common.CouponApplicationView;
import com.pizzify.promotion.application.facade.PromotionReportingFacade;
import com.pizzify.reporting.domain.gateway.CouponUsageGateway;
import com.pizzify.reporting.domain.gateway.view.CouponUsage;
import com.pizzify.reporting.domain.valueobject.Money;
import com.pizzify.reporting.domain.valueobject.Period;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * ACL: lê as aplicações de cupom do período pela porta pública {@code PromotionReportingFacade}
 * (contexto promotion, 007) e traduz {@code CouponApplicationView} para a view própria {@link CouponUsage}.
 */
@Component
@RequiredArgsConstructor
public class CouponUsageAclAdapter implements CouponUsageGateway {

    private final PromotionReportingFacade promotionReportingFacade;

    @Override
    public List<CouponUsage> findApplications(final Period period) {
        return promotionReportingFacade.findApplications(period.startsAt(), period.endsAt()).stream()
            .map(CouponUsageAclAdapter::toCouponUsage)
            .toList();
    }

    private static CouponUsage toCouponUsage(final CouponApplicationView view) {
        return new CouponUsage(
            view.orderId(),
            view.couponCode(),
            Money.of(view.discountAmount()),
            view.appliedAt());
    }
}
