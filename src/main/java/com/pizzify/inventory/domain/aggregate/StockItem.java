package com.pizzify.inventory.domain.aggregate;

import com.pizzify.inventory.domain.enums.InventoryErrorCodes;
import com.pizzify.inventory.domain.enums.StockItemStatus;
import com.pizzify.inventory.domain.enums.UnitOfMeasure;
import com.pizzify.inventory.domain.validator.StockItemValidator;
import com.pizzify.inventory.domain.valueobject.Quantity;
import com.pizzify.shared.domain.common.AggregateRoot;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.exception.NotificationException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import com.pizzify.shared.domain.validation.ValidationHandler;
import com.pizzify.shared.domain.validation.handler.Notification;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * Insumo (item de estoque): fonte da verdade do saldo. Nasce ativo com saldo {@code ZERO}; o
 * {@code currentQuantity} nunca é editado pelo cadastro — só muda por movimentação
 * ({@code receive}/{@code issue}/{@code consumeForProduction}/{@code adjustTo}). A unidade de medida só muda
 * enquanto não há saldo. Movimentação manual nunca deixa o saldo negativo ({@code issue}); a baixa por pedido
 * ({@code consumeForProduction}) reflete o fato consumado e admite ruptura (saldo negativo). Aggregate Root.
 */
public final class StockItem extends AggregateRoot<StockItemId> {

    private static final int MAX_SCALE = 3;

    private String name;
    private UnitOfMeasure unitOfMeasure;
    private Quantity currentQuantity;
    private Quantity minimumQuantity;
    private StockItemStatus status;
    private final Instant createdAt;
    private Instant updatedAt;

    private StockItem(
        final StockItemId id,
        final String name,
        final UnitOfMeasure unitOfMeasure,
        final Quantity currentQuantity,
        final Quantity minimumQuantity,
        final StockItemStatus status,
        final Instant createdAt,
        final Instant updatedAt
    ) {
        super(id);
        this.name = name;
        this.unitOfMeasure = unitOfMeasure;
        this.currentQuantity = currentQuantity;
        this.minimumQuantity = minimumQuantity;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Cria um insumo ativo, com saldo {@code ZERO}; acumula as violações de cadastro num único
     * {@link Notification}.
     *
     * @throws DomainException quando algum campo é inválido.
     */
    public static StockItem create(
        final String name,
        final UnitOfMeasure unitOfMeasure,
        final BigDecimal rawMinimum
    ) {
        final Notification notification = Notification.create();
        final Quantity minimum = notification.validate(() -> minimumFrom(rawMinimum));
        final Instant now = Instant.now();

        final StockItem item = new StockItem(
            StockItemId.newId(),
            trimmed(name),
            unitOfMeasure,
            Quantity.ZERO,
            minimum,
            StockItemStatus.ACTIVE,
            now,
            now
        );

        item.validate(notification);
        throwIfInvalid(notification);
        return item;
    }

    public static StockItem reconstitute(
        final StockItemId id,
        final String name,
        final UnitOfMeasure unitOfMeasure,
        final Quantity currentQuantity,
        final Quantity minimumQuantity,
        final StockItemStatus status,
        final Instant createdAt,
        final Instant updatedAt
    ) {
        return new StockItem(id, name, unitOfMeasure, currentQuantity, minimumQuantity, status, createdAt, updatedAt);
    }

    /**
     * Atualiza os dados cadastrais (nome, unidade, mínimo) — nunca o saldo. Recusa trocar a unidade quando
     * já há saldo ({@code currentQuantity != ZERO} → {@code inventory.item.unit.locked}).
     *
     * @throws DomainException quando algum campo é inválido ou a unidade está travada.
     */
    public void updateDetails(final String name, final UnitOfMeasure unitOfMeasure, final BigDecimal rawMinimum) {
        final Notification notification = Notification.create();
        final Quantity newMinimum = notification.validate(() -> minimumFrom(rawMinimum));

        if (unitOfMeasure != this.unitOfMeasure && !this.currentQuantity.isZero()) {
            notification.append(ErrorMessage.of(
                InventoryErrorCodes.INVENTORY_ITEM_UNIT_LOCKED,
                "Não é possível trocar a unidade de medida de um insumo que já tem saldo.",
                "unitOfMeasure"));
        } else {
            this.unitOfMeasure = unitOfMeasure;
        }

        this.name = trimmed(name);
        if (newMinimum != null) {
            this.minimumQuantity = newMinimum;
        }
        this.updatedAt = Instant.now();

        validate(notification);
        throwIfInvalid(notification);
    }

    public void activate() {
        this.status = StockItemStatus.ACTIVE;
        this.updatedAt = Instant.now();
    }

    public void deactivate() {
        this.status = StockItemStatus.INACTIVE;
        this.updatedAt = Instant.now();
    }

    /**
     * Entrada: soma ao saldo. Exige o insumo ativo.
     */
    public void receive(final Quantity quantity) {
        requireActive();
        this.currentQuantity = this.currentQuantity.add(quantity);
        this.updatedAt = Instant.now();
    }

    /**
     * Saída/perda manual: debita do saldo recusando resultado negativo.
     *
     * @throws DomainException quando o insumo está inativo ou o saldo é insuficiente
     *                         ({@code inventory.stock.insufficient}).
     */
    public void issue(final Quantity quantity) {
        requireActive();
        final Quantity resulting = this.currentQuantity.subtract(quantity);
        if (resulting.isNegative()) {
            throw DomainException.with(ErrorMessage.of(
                InventoryErrorCodes.INVENTORY_STOCK_INSUFFICIENT,
                "Saldo insuficiente para a saída solicitada.",
                "quantity")
            );
        }
        this.currentQuantity = resulting;
        this.updatedAt = Instant.now();
    }

    /**
     * Baixa por pedido: debita o consumo refletindo o fato consumado — <b>permite</b> saldo negativo
     * (ruptura). Não exige o insumo ativo (o consumo da produção é real, independentemente do cadastro).
     */
    public void consumeForProduction(final Quantity quantity) {
        this.currentQuantity = this.currentQuantity.subtract(quantity);
        this.updatedAt = Instant.now();
    }

    /**
     * Ajuste de inventário: acerta o saldo para a quantidade apurada.
     *
     * @throws DomainException quando o insumo está inativo.
     */
    public void adjustTo(final Quantity counted) {
        requireActive();
        this.currentQuantity = counted;
        this.updatedAt = Instant.now();
    }

    /**
     * @throws DomainException quando o insumo está inativo ({@code inventory.item.inactive}).
     */
    public void requireActive() {
        if (this.status == StockItemStatus.INACTIVE) {
            throw DomainException.with(ErrorMessage.of(
                InventoryErrorCodes.INVENTORY_ITEM_INACTIVE,
                "Insumo inativo não aceita movimentação.",
                "status")
            );
        }
    }

    public boolean isBelowMinimum() {
        return this.currentQuantity.isLessThan(this.minimumQuantity);
    }

    @Override
    public void validate(final ValidationHandler handler) {
        new StockItemValidator(this, handler).validate();
    }

    /**
     * Converte o mínimo bruto (vindo do cadastro) em {@link Quantity}, recusando valor ausente, negativo ou
     * com mais de 3 casas decimais com o código específico do campo (em vez de estourar
     * {@link IllegalArgumentException} de {@code Quantity.of}).
     *
     * @throws DomainException {@code inventory.item.minimum.invalid}.
     */
    private static Quantity minimumFrom(final BigDecimal raw) {
        if (raw == null || raw.signum() < 0 || raw.scale() > MAX_SCALE) {
            throw DomainException.with(ErrorMessage.of(
                InventoryErrorCodes.INVENTORY_ITEM_MINIMUM_INVALID,
                "Quantidade mínima deve ser maior ou igual a zero, com no máximo 3 casas decimais.",
                "minimumQuantity")
            );
        }
        return Quantity.of(raw);
    }

    private static void throwIfInvalid(final Notification notification) {
        if (notification.hasErrors()) {
            throw NotificationException.with(notification.getErrors());
        }
    }

    private static String trimmed(final String value) {
        return value == null ? null : value.trim();
    }

    public String getName() {
        return name;
    }

    public UnitOfMeasure getUnitOfMeasure() {
        return unitOfMeasure;
    }

    public Quantity getCurrentQuantity() {
        return currentQuantity;
    }

    public Quantity getMinimumQuantity() {
        return minimumQuantity;
    }

    public StockItemStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public boolean equals(final Object o) {
        return super.equals(o);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }
}
