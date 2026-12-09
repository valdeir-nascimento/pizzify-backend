package com.pizzify.inventory.domain.aggregate;

import com.pizzify.inventory.domain.enums.InventoryErrorCodes;
import com.pizzify.inventory.domain.enums.MovementType;
import com.pizzify.inventory.domain.valueobject.Quantity;
import com.pizzify.shared.domain.common.AggregateRoot;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import com.pizzify.shared.domain.validation.ValidationHandler;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Movimentação de estoque: registro <b>imutável</b> que altera o saldo de um insumo. O saldo do insumo é o
 * resultado acumulado das movimentações. Tipos: entrada (+), saída (−), perda (−) e ajuste (acerta). A
 * origem ({@code orderId}/{@code productId}) só é preenchida na baixa por pedido ({@code issueForOrder}).
 * Sem FK cross-context: {@code orderId}/{@code productId} são apenas UUIDs opacos. Aggregate Root.
 */
public final class StockMovement extends AggregateRoot<StockMovementId> {

    private static final int MAX_SCALE = 3;

    private final StockItemId stockItemId;
    private final MovementType type;
    private final Quantity quantity;
    private final String reason;
    private final UUID orderId;
    private final UUID productId;
    private final Instant occurredAt;

    StockMovement(
        final StockMovementId id,
        final StockItemId stockItemId,
        final MovementType type,
        final Quantity quantity,
        final String reason,
        final UUID orderId,
        final UUID productId,
        final Instant occurredAt
    ) {
        super(id);
        this.stockItemId = stockItemId;
        this.type = type;
        this.quantity = quantity;
        this.reason = reason;
        this.orderId = orderId;
        this.productId = productId;
        this.occurredAt = occurredAt;
    }

    public static StockMovement entry(final StockItemId stockItemId, final Quantity quantity, final String reason) {
        requirePositive(quantity);
        return delta(stockItemId, MovementType.ENTRY, quantity, reason);
    }

    public static StockMovement issue(final StockItemId stockItemId, final Quantity quantity, final String reason) {
        requirePositive(quantity);
        return delta(stockItemId, MovementType.ISSUE, quantity, reason);
    }

    public static StockMovement loss(final StockItemId stockItemId, final Quantity quantity, final String reason) {
        requirePositive(quantity);
        return delta(stockItemId, MovementType.LOSS, quantity, reason);
    }

    public static StockMovement adjustment(final StockItemId stockItemId, final Quantity quantity, final String reason) {
        if (quantity == null || quantity.isNegative()) {
            throw invalidQuantity();
        }
        return delta(stockItemId, MovementType.ADJUSTMENT, quantity, reason);
    }

    /**
     * Saída originada da baixa por pedido: carimba a origem ({@code orderId}/{@code productId}).
     */
    public static StockMovement issueForOrder(
        final StockItemId stockItemId, final Quantity quantity, final UUID orderId, final UUID productId) {
        requirePositive(quantity);
        return StockMovement.builder()
            .id(StockMovementId.newId())
            .stockItemId(stockItemId)
            .type(MovementType.ISSUE)
            .quantity(quantity)
            .reason(null)
            .orderId(orderId)
            .productId(productId)
            .occurredAt(Instant.now())
            .build();
    }

    /**
     * Ponto único de montagem do agregado. O {@link #build()} reconstitui sem validar (confia nos dados); as
     * fábricas de negócio ({@link #entry}/{@link #issue}/{@link #loss}/{@link #adjustment}/{@link #issueForOrder})
     * montam por aqui após validarem a quantidade.
     */
    public static StockMovementBuilder builder() {
        return new StockMovementBuilder();
    }

    /**
     * Converte uma quantidade bruta (do request) em {@link Quantity}, recusando ausente, negativa ou com mais
     * de 3 casas decimais com o código do movimento (em vez de estourar {@link IllegalArgumentException}).
     * A regra de {@code > 0} para delta é aplicada nas factories.
     *
     * @throws DomainException {@code inventory.movement.quantity.invalid}.
     */
    public static Quantity quantityOf(final BigDecimal raw) {
        if (raw == null || raw.signum() < 0 || raw.scale() > MAX_SCALE) {
            throw invalidQuantity();
        }
        return Quantity.of(raw);
    }

    private static StockMovement delta(
        final StockItemId stockItemId, final MovementType type, final Quantity quantity, final String reason) {
        return StockMovement.builder()
            .id(StockMovementId.newId())
            .stockItemId(stockItemId)
            .type(type)
            .quantity(quantity)
            .reason(normalize(reason))
            .orderId(null)
            .productId(null)
            .occurredAt(Instant.now())
            .build();
    }

    private static void requirePositive(final Quantity quantity) {
        if (quantity == null || !quantity.isPositive()) {
            throw invalidQuantity();
        }
    }

    private static DomainException invalidQuantity() {
        return DomainException.with(ErrorMessage.of(
            InventoryErrorCodes.INVENTORY_MOVEMENT_QUANTITY_INVALID,
            "Quantidade da movimentação é inválida.",
            "quantity"));
    }

    private static String normalize(final String reason) {
        if (reason == null) {
            return null;
        }
        final String trimmed = reason.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    @Override
    public void validate(final ValidationHandler handler) {
        // Movimentação é validada na construção (factories) e imutável depois; nada a revalidar.
    }

    public StockItemId getStockItemId() {
        return stockItemId;
    }

    public MovementType getType() {
        return type;
    }

    public Quantity getQuantity() {
        return quantity;
    }

    public String getReason() {
        return reason;
    }

    public UUID getOrderId() {
        return orderId;
    }

    public UUID getProductId() {
        return productId;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }
}
