package com.pizzify.reporting.domain.gateway;

import com.pizzify.reporting.domain.gateway.view.CouponUsage;
import com.pizzify.reporting.domain.valueobject.Period;

import java.util.List;

/**
 * Porta (ACL) para ler as aplicações de cupom de um período no contexto de Promoções (007).
 * Implementada em {@code reporting.infrastructure.acl} sobre a porta pública {@code PromotionReportingFacade}.
 */
public interface CouponUsageGateway {
    List<CouponUsage> findApplications(Period period);
}
