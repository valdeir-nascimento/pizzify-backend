package com.pizzify.inventory.domain.aggregate;

import com.pizzify.shared.domain.common.AggregateRoot;
import com.pizzify.shared.domain.validation.ValidationHandler;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Consumo de um pedido: snapshot imutável da baixa de insumos (linhas consumidas + ignoradas). No máximo um
 * por pedido (dedup garantido por {@code existsByOrderId} antes de registrar). A referência ao pedido é um
 * {@link UUID} opaco (sem FK cross-context). Aggregate Root.
 */
public final class OrderConsumption extends AggregateRoot<OrderConsumptionId> {

    private final UUID orderId;
    private final List<ConsumptionLine> lines;
    private final Instant consumedAt;

    OrderConsumption(
        final OrderConsumptionId id,
        final UUID orderId,
        final List<ConsumptionLine> lines,
        final Instant consumedAt
    ) {
        super(id);
        this.orderId = orderId;
        this.lines = lines;
        this.consumedAt = consumedAt;
    }

    public static OrderConsumption of(final UUID orderId, final List<ConsumptionLine> lines) {
        return OrderConsumption.builder()
            .id(OrderConsumptionId.newId())
            .orderId(orderId)
            .lines(lines)
            .consumedAt(Instant.now())
            .build();
    }

    /**
     * Ponto único de montagem do agregado. O {@link #build()} reconstitui sem validar (confia nos dados),
     * aplicando a cópia defensiva null-safe das linhas; as fábricas de negócio ({@link #of}) montam por aqui.
     */
    public static OrderConsumptionBuilder builder() {
        return new OrderConsumptionBuilder();
    }

    @Override
    public void validate(final ValidationHandler handler) {
    }

    public UUID getOrderId() {
        return orderId;
    }

    public List<ConsumptionLine> getLines() {
        return lines;
    }

    public Instant getConsumedAt() {
        return consumedAt;
    }
}
