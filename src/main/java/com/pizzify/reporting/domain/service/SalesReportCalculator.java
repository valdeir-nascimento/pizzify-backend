package com.pizzify.reporting.domain.service;

import com.pizzify.reporting.domain.gateway.view.CouponUsage;
import com.pizzify.reporting.domain.gateway.view.OrderSales;
import com.pizzify.reporting.domain.report.SalesReport;
import com.pizzify.reporting.domain.valueobject.Money;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Calcula o relatório de vendas (regra de negócio no domínio).
 *
 * <p>Considera os pedidos do período <b>exceto os cancelados</b>. O faturamento é <b>líquido</b>: o
 * bruto (soma dos totais) menos os descontos de cupom <b>atribuídos aos pedidos considerados</b>
 * (casados por {@code orderId}). Descontos de pedidos cancelados ou fora do período não entram.
 */
public class SalesReportCalculator {

    private static final String CANCELLED = "CANCELLED";

    public SalesReport calculate(final List<OrderSales> orders, final List<CouponUsage> applications) {
        final Map<UUID, Money> discountByOrder = new HashMap<>();
        for (final CouponUsage application : applications) {
            discountByOrder.put(application.orderId(), application.discount());
        }

        Money gross = Money.zero();
        Money totalDiscount = Money.zero();
        long orderCount = 0;

        for (final OrderSales order : orders) {
            if (CANCELLED.equals(order.status())) {
                continue;
            }
            gross = gross.add(order.total());
            final Money discount = discountByOrder.get(order.orderId());
            if (discount != null) {
                totalDiscount = totalDiscount.add(discount);
            }
            orderCount++;
        }

        final Money net = gross.subtract(totalDiscount);
        final Money averageTicket = net.divide(orderCount);
        return SalesReport.of(gross, totalDiscount, net, orderCount, averageTicket);
    }
}
