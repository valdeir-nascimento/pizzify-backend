package com.pizzify.reporting.domain.gateway;

import com.pizzify.reporting.domain.gateway.view.KitchenProduction;
import com.pizzify.reporting.domain.valueobject.Period;

import java.util.List;

/**
 * Porta (ACL) para ler as comandas abertas em um período no contexto de Cozinha (006). Implementada em
 * {@code reporting.infrastructure.acl} sobre a porta pública {@code KitchenReportingFacade}.
 */
public interface KitchenProductionGateway {
    List<KitchenProduction> findProduction(Period period);
}
