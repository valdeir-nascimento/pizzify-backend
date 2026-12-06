package com.pizzify.reporting.domain.gateway;

import com.pizzify.reporting.domain.gateway.view.OrderSales;
import com.pizzify.reporting.domain.valueobject.Period;

import java.util.List;

/**
 * Porta (ACL) para ler os pedidos de um período no contexto de Pedidos (005). Implementada em
 * {@code reporting.infrastructure.acl} sobre a porta pública {@code OrderReportingFacade}.
 */
public interface OrderSalesGateway {
    List<OrderSales> findSales(Period period);
}
