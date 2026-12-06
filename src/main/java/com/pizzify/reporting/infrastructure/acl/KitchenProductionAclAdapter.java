package com.pizzify.reporting.infrastructure.acl;

import com.pizzify.kitchen.application.common.KitchenProductionView;
import com.pizzify.kitchen.application.facade.KitchenReportingFacade;
import com.pizzify.reporting.domain.gateway.KitchenProductionGateway;
import com.pizzify.reporting.domain.gateway.view.KitchenProduction;
import com.pizzify.reporting.domain.valueobject.Period;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * ACL: lê as comandas abertas no período pela porta pública {@code KitchenReportingFacade} (contexto
 * kitchen, 006) e traduz {@code KitchenProductionView} para a view própria {@link KitchenProduction}.
 */
@Component
@RequiredArgsConstructor
public class KitchenProductionAclAdapter implements KitchenProductionGateway {

    private final KitchenReportingFacade kitchenReportingFacade;

    @Override
    public List<KitchenProduction> findProduction(final Period period) {
        return kitchenReportingFacade.findProduction(period.startsAt(), period.endsAt()).stream()
            .map(view -> new KitchenProduction(view.status(), view.openedAt(), view.readyAt()))
            .toList();
    }
}
