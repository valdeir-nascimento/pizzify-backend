package com.pizzify.reporting.support;

import com.pizzify.reporting.domain.gateway.view.CouponUsage;
import com.pizzify.reporting.domain.gateway.view.KitchenProduction;
import com.pizzify.reporting.domain.gateway.view.OrderSales;
import com.pizzify.reporting.domain.gateway.view.ProductLine;
import com.pizzify.reporting.domain.valueobject.Money;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Fixtures dos testes do contexto Relatórios (Test Data Builder): monta as projeções de leitura
 * (OrderSales/ProductLine/CouponUsage/KitchenProduction) com padrões sensatos e sobrescritas fluentes,
 * para os testes dos calculadores de domínio e dos use cases.
 */
public final class ReportingTestData {

    private static final Instant DEFAULT_INSTANT = Instant.parse("2026-12-05T12:00:00Z");

    private ReportingTestData() {
    }

    public static Money money(final String amount) {
        return Money.of(new BigDecimal(amount));
    }

    public static ProductLine line(final String name, final int quantity, final String revenue) {
        return new ProductLine(UUID.randomUUID(), name, quantity, money(revenue));
    }

    public static ProductLine line(final UUID productId, final String name, final int quantity, final String revenue) {
        return new ProductLine(productId, name, quantity, money(revenue));
    }

    public static CouponUsage couponUsage(final String code, final String discount) {
        return new CouponUsage(UUID.randomUUID(), code, money(discount), DEFAULT_INSTANT);
    }

    public static CouponUsage couponUsage(final UUID orderId, final String code, final String discount) {
        return new CouponUsage(orderId, code, money(discount), DEFAULT_INSTANT);
    }

    public static OrderSalesBuilder anOrderSales() {
        return new OrderSalesBuilder();
    }

    public static KitchenProductionBuilder aKitchenTicket() {
        return new KitchenProductionBuilder();
    }

    public static final class OrderSalesBuilder {
        private UUID orderId = UUID.randomUUID();
        private Money total = money("100.00");
        private String status = "RECEIVED";
        private Instant createdAt = DEFAULT_INSTANT;
        private final List<ProductLine> items = new ArrayList<>();

        public OrderSalesBuilder withOrderId(final UUID orderId) {
            this.orderId = orderId;
            return this;
        }

        public OrderSalesBuilder withTotal(final String total) {
            this.total = money(total);
            return this;
        }

        public OrderSalesBuilder withStatus(final String status) {
            this.status = status;
            return this;
        }

        public OrderSalesBuilder cancelled() {
            this.status = "CANCELLED";
            return this;
        }

        public OrderSalesBuilder withCreatedAt(final Instant createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public OrderSalesBuilder withItem(final ProductLine line) {
            this.items.add(line);
            return this;
        }

        public OrderSalesBuilder withItems(final ProductLine... lines) {
            this.items.addAll(List.of(lines));
            return this;
        }

        public OrderSales build() {
            return new OrderSales(orderId, total, status, createdAt, List.copyOf(items));
        }
    }

    public static final class KitchenProductionBuilder {
        private String status = "QUEUED";
        private Instant openedAt = DEFAULT_INSTANT;
        private Instant explicitReadyAt;
        private Long readyAfterMinutes;

        public KitchenProductionBuilder withStatus(final String status) {
            this.status = status;
            return this;
        }

        public KitchenProductionBuilder queued() {
            this.status = "QUEUED";
            return this;
        }

        public KitchenProductionBuilder inProgress() {
            this.status = "IN_PROGRESS";
            return this;
        }

        public KitchenProductionBuilder cancelled() {
            this.status = "CANCELLED";
            return this;
        }

        /** Comanda pronta {@code minutes} minutos após a abertura (para o tempo médio). */
        public KitchenProductionBuilder readyAfter(final long minutes) {
            this.status = "READY";
            this.readyAfterMinutes = minutes;
            return this;
        }

        public KitchenProductionBuilder withOpenedAt(final Instant openedAt) {
            this.openedAt = openedAt;
            return this;
        }

        public KitchenProductionBuilder withReadyAt(final Instant readyAt) {
            this.explicitReadyAt = readyAt;
            return this;
        }

        public KitchenProduction build() {
            final Instant readyAt = explicitReadyAt != null
                ? explicitReadyAt
                : (readyAfterMinutes != null ? openedAt.plusSeconds(readyAfterMinutes * 60) : null);
            return new KitchenProduction(status, openedAt, readyAt);
        }
    }
}
