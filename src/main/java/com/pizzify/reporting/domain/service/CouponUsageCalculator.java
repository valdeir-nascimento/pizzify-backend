package com.pizzify.reporting.domain.service;

import com.pizzify.reporting.domain.gateway.view.CouponUsage;
import com.pizzify.reporting.domain.report.CouponUsageLine;
import com.pizzify.reporting.domain.report.CouponUsageReport;
import com.pizzify.reporting.domain.valueobject.Money;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Calcula o relatório de uso de cupons (regra de negócio no domínio): número de pedidos com cupom
 * (aplicações do período), desconto total concedido e o detalhamento por código, ordenado por número
 * de usos (desempate por código).
 */
public class CouponUsageCalculator {

    public CouponUsageReport calculate(final List<CouponUsage> applications) {
        Money totalDiscount = Money.zero();
        final Map<String, Accumulator> byCode = new LinkedHashMap<>();

        for (final CouponUsage application : applications) {
            totalDiscount = totalDiscount.add(application.discount());
            byCode.computeIfAbsent(application.couponCode(), key -> new Accumulator())
                .add(application.discount());
        }

        final List<CouponUsageLine> lines = byCode.entrySet().stream()
            .map(entry -> new CouponUsageLine(entry.getKey(), entry.getValue().uses, entry.getValue().discount))
            .sorted(Comparator.comparingLong(CouponUsageLine::uses).reversed()
                .thenComparing(CouponUsageLine::couponCode))
            .toList();

        return CouponUsageReport.of(applications.size(), totalDiscount, lines);
    }

    private static final class Accumulator {
        private long uses;
        private Money discount = Money.zero();

        private void add(final Money addedDiscount) {
            this.uses++;
            this.discount = this.discount.add(addedDiscount);
        }
    }
}
