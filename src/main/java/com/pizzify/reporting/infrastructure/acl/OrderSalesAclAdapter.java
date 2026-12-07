package com.pizzify.reporting.infrastructure.acl;

import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.order.application.facade.OrderReportingFacade;
import com.pizzify.reporting.domain.gateway.OrderSalesGateway;
import com.pizzify.reporting.domain.gateway.view.OrderSales;
import com.pizzify.reporting.domain.gateway.view.ProductLine;
import com.pizzify.reporting.domain.valueobject.Money;
import com.pizzify.reporting.domain.valueobject.Period;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * ACL: lê as vendas do período pela porta pública {@code OrderReportingFacade} (contexto order, 005) e
 * traduz {@code OrderResponse} para a view própria {@link OrderSales}. Único ponto do Relatórios que
 * conhece o order. Falha técnica da porta propaga.
 */
@Component
@RequiredArgsConstructor
public class OrderSalesAclAdapter implements OrderSalesGateway {

    private final OrderReportingFacade orderReportingFacade;

    @Override
    public List<OrderSales> findSales(final Period period) {
        return orderReportingFacade.findSales(period.startsAt(), period.endsAt()).stream()
            .map(OrderSalesAclAdapter::toOrderSales)
            .toList();
    }

    private static OrderSales toOrderSales(final OrderResponse order) {
        final List<ProductLine> items = order.items().stream()
            .map(item -> new ProductLine(
                item.productId(),
                item.productName(),
                item.quantity(),
                Money.of(item.subtotal())))
            .toList();
        return new OrderSales(
            order.id(),
            Money.of(order.total()),
            order.status(),
            order.createdAt(),
            items);
    }
}
