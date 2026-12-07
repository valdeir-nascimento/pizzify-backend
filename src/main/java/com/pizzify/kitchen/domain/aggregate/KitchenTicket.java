package com.pizzify.kitchen.domain.aggregate;

import com.pizzify.kitchen.domain.enums.KitchenErrorCodes;
import com.pizzify.kitchen.domain.enums.ProductionStatus;
import com.pizzify.kitchen.domain.validator.KitchenTicketValidator;
import com.pizzify.shared.domain.common.AggregateRoot;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.exception.NotificationException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import com.pizzify.shared.domain.validation.ValidationHandler;
import com.pizzify.shared.domain.validation.handler.Notification;

import java.time.Instant;
import java.util.*;

public final class KitchenTicket extends AggregateRoot<KitchenTicketId> {

    private final UUID orderId;
    private final List<TicketItem> items;
    private ProductionStatus status;
    private final Instant openedAt;
    private Instant startedAt;
    private Instant readyAt;
    private Instant cancelledAt;

    private KitchenTicket(
        final KitchenTicketId id,
        final UUID orderId,
        final List<TicketItem> items,
        final ProductionStatus status,
        final Instant openedAt,
        final Instant startedAt,
        final Instant readyAt,
        final Instant cancelledAt
    ) {
        super(id);
        this.orderId = orderId;
        this.items = items;
        this.status = status;
        this.openedAt = openedAt;
        this.startedAt = startedAt;
        this.readyAt = readyAt;
        this.cancelledAt = cancelledAt;
    }

    /**
     * Abre uma comanda {@code QUEUED} válida: copia o snapshot de itens do pedido (nome + quantidade),
     * carimba {@code openedAt} e valida (≥1 item, quantidade ≥1), acumulando as violações num
     * {@link Notification}.
     *
     * @throws DomainException quando a comanda é inválida.
     */
    public static KitchenTicket open(final UUID orderId, final List<TicketItemDraft> itemDrafts) {
        final List<TicketItem> items = itemDrafts == null
            ? List.of()
            : itemDrafts.stream()
            .map(draft -> TicketItem.of(draft.productId(), draft.productName(), draft.quantity()))
            .toList();

        final KitchenTicket ticket = new KitchenTicket(
            KitchenTicketId.newId(),
            orderId,
            items,
            ProductionStatus.QUEUED,
            Instant.now(),
            null,
            null,
            null
        );

        final Notification notification = Notification.create();
        ticket.validate(notification);
        if (notification.hasErrors()) {
            throw NotificationException.with(notification.getErrors());
        }
        return ticket;
    }

    public static KitchenTicket reconstitute(
        final KitchenTicketId id,
        final UUID orderId,
        final List<TicketItem> items,
        final ProductionStatus status,
        final Instant openedAt,
        final Instant startedAt,
        final Instant readyAt,
        final Instant cancelledAt
    ) {
        return new KitchenTicket(
            id,
            orderId,
            Collections.unmodifiableList(new ArrayList<>(items)),
            status,
            openedAt,
            startedAt,
            readyAt,
            cancelledAt
        );
    }

    /**
     * Inicia o preparo: {@code QUEUED → IN_PROGRESS}, carimbando {@code startedAt}.
     *
     * @throws DomainException quando a comanda não está {@code QUEUED} ({@code kitchen.transition.invalid}).
     */
    public void startPreparation() {
        if (status != ProductionStatus.QUEUED) {
            throw DomainException.with(ErrorMessage.of(
                KitchenErrorCodes.KITCHEN_TRANSITION_INVALID, "Só uma comanda na fila pode iniciar o preparo."));
        }
        this.status = ProductionStatus.IN_PROGRESS;
        this.startedAt = Instant.now();
    }

    /**
     * Marca a comanda como pronta: {@code IN_PROGRESS → READY}, carimbando {@code readyAt}. O sinal de
     * avanço do pedido (best-effort) é emitido pelo use case, não pelo domínio.
     *
     * @throws DomainException quando a comanda não está {@code IN_PROGRESS} ({@code kitchen.transition.invalid}).
     */
    public void markReady() {
        if (status != ProductionStatus.IN_PROGRESS) {
            throw DomainException.with(ErrorMessage.of(
                KitchenErrorCodes.KITCHEN_TRANSITION_INVALID, "Só uma comanda em produção pode ficar pronta."));
        }
        this.status = ProductionStatus.READY;
        this.readyAt = Instant.now();
    }

    /**
     * Cancela a comanda, permitido só em {@code QUEUED} ou {@code IN_PROGRESS}, carimbando {@code cancelledAt}.
     *
     * @throws DomainException fora da janela de cancelamento ({@code kitchen.cancel.not_allowed}).
     */
    public void cancel() {
        if (status != ProductionStatus.QUEUED && status != ProductionStatus.IN_PROGRESS) {
            throw DomainException.with(ErrorMessage.of(
                KitchenErrorCodes.KITCHEN_CANCEL_NOT_ALLOWED, "Comanda não pode ser cancelada neste estado."));
        }
        this.status = ProductionStatus.CANCELLED;
        this.cancelledAt = Instant.now();
    }

    @Override
    public void validate(final ValidationHandler handler) {
        new KitchenTicketValidator(this, handler).validate();
    }

    public UUID getOrderId() {
        return orderId;
    }

    public List<TicketItem> getItems() {
        return items;
    }

    public ProductionStatus getStatus() {
        return status;
    }

    public Instant getOpenedAt() {
        return openedAt;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public Instant getReadyAt() {
        return readyAt;
    }

    public Instant getCancelledAt() {
        return cancelledAt;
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
