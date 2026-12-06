package com.pizzify.reporting.domain.service;

import com.pizzify.reporting.domain.enums.ProductSortBy;
import com.pizzify.reporting.domain.gateway.view.OrderSales;
import com.pizzify.reporting.domain.gateway.view.ProductLine;
import com.pizzify.reporting.domain.report.ProductRanking;
import com.pizzify.reporting.domain.report.ProductSales;
import com.pizzify.reporting.domain.valueobject.Money;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Calcula o ranking de produtos mais vendidos (regra de negócio no domínio).
 *
 * <p>Agrega os itens dos pedidos do período <b>exceto os cancelados</b> por produto (soma quantidade e
 * receita bruta). Ordena pelo critério pedido (quantidade ou receita), com <b>desempate
 * determinístico</b> (outro indicador, depois nome, depois id), e aplica o top-N quando informado.
 */
public class ProductRankingCalculator {

    private static final String CANCELLED = "CANCELLED";

    public ProductRanking calculate(final List<OrderSales> orders, final ProductSortBy sortBy, final Integer limit) {
        final Map<UUID, Accumulator> byProduct = new LinkedHashMap<>();
        for (final OrderSales order : orders) {
            if (CANCELLED.equals(order.status())) {
                continue;
            }
            for (final ProductLine line : order.items()) {
                byProduct.computeIfAbsent(line.productId(), key -> new Accumulator(line.productName()))
                    .add(line.quantity(), line.revenue());
            }
        }

        final ProductSortBy criterion = sortBy == null ? ProductSortBy.QUANTITY : sortBy;
        List<ProductSales> items = byProduct.entrySet().stream()
            .map(entry -> new ProductSales(
                entry.getKey(),
                entry.getValue().name,
                entry.getValue().quantity,
                entry.getValue().revenue))
            .sorted(comparator(criterion))
            .toList();

        if (limit != null && limit >= 0 && items.size() > limit) {
            items = items.subList(0, limit);
        }
        return ProductRanking.of(items);
    }

    private static Comparator<ProductSales> comparator(final ProductSortBy sortBy) {
        final Comparator<ProductSales> byQuantity = Comparator.comparingLong(ProductSales::totalQuantity).reversed();
        final Comparator<ProductSales> byRevenue =
            Comparator.comparing((ProductSales p) -> p.totalRevenue().amount()).reversed();
        final Comparator<ProductSales> tieBreak =
            Comparator.comparing(ProductSales::productName).thenComparing(p -> p.productId().toString());

        return sortBy == ProductSortBy.REVENUE
            ? byRevenue.thenComparing(byQuantity).thenComparing(tieBreak)
            : byQuantity.thenComparing(byRevenue).thenComparing(tieBreak);
    }

    private static final class Accumulator {
        private final String name;
        private long quantity;
        private Money revenue = Money.zero();

        private Accumulator(final String name) {
            this.name = name;
        }

        private void add(final int addedQuantity, final Money addedRevenue) {
            this.quantity += addedQuantity;
            this.revenue = this.revenue.add(addedRevenue);
        }
    }
}
