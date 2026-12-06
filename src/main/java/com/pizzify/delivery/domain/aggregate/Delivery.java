package com.pizzify.delivery.domain.aggregate;

import com.pizzify.delivery.domain.enums.DeliveryErrorCodes;
import com.pizzify.delivery.domain.enums.DeliveryStatus;
import com.pizzify.delivery.domain.validator.DeliveryValidator;
import com.pizzify.delivery.domain.valueobject.CustomerContactSnapshot;
import com.pizzify.delivery.domain.valueobject.DeliveryAddressSnapshot;
import com.pizzify.shared.domain.common.AggregateRoot;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.exception.NotificationException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import com.pizzify.shared.domain.validation.ValidationHandler;
import com.pizzify.shared.domain.validation.handler.Notification;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Entrega de um pedido. Guarda um snapshot imutável do endereço de entrega e do contato do cliente
 * (copiado do pedido no registro); só {@code status}, {@code courierId}, {@code failureReason} e os
 * marcos de tempo evoluem. Ciclo {@code AWAITING_DISPATCH → EN_ROUTE → DELIVERED}, com desvio
 * {@code EN_ROUTE → FAILED} e reespacho {@code FAILED → EN_ROUTE}. Uma entrega por pedido.
 */
public final class Delivery extends AggregateRoot<DeliveryId> {

    private final UUID orderId;
    private final DeliveryAddressSnapshot address;
    private final CustomerContactSnapshot contact;
    private UUID courierId;
    private DeliveryStatus status;
    private String failureReason;
    private final Instant openedAt;
    private Instant dispatchedAt;
    private Instant deliveredAt;
    private Instant failedAt;

    private Delivery(
        final DeliveryId id,
        final UUID orderId,
        final DeliveryAddressSnapshot address,
        final CustomerContactSnapshot contact,
        final UUID courierId,
        final DeliveryStatus status,
        final String failureReason,
        final Instant openedAt,
        final Instant dispatchedAt,
        final Instant deliveredAt,
        final Instant failedAt
    ) {
        super(id);
        this.orderId = orderId;
        this.address = address;
        this.contact = contact;
        this.courierId = courierId;
        this.status = status;
        this.failureReason = failureReason;
        this.openedAt = openedAt;
        this.dispatchedAt = dispatchedAt;
        this.deliveredAt = deliveredAt;
        this.failedAt = failedAt;
    }

    /**
     * Registra uma entrega {@code AWAITING_DISPATCH} válida: guarda o snapshot (endereço + contato),
     * carimba {@code openedAt} e valida (snapshot presente), acumulando as violações num
     * {@link Notification}.
     *
     * @throws DomainException quando a entrega é inválida.
     */
    public static Delivery register(
        final UUID orderId,
        final DeliveryAddressSnapshot address,
        final CustomerContactSnapshot contact
    ) {
        final Delivery delivery = new Delivery(
            DeliveryId.newId(),
            orderId,
            address,
            contact,
            null,
            DeliveryStatus.AWAITING_DISPATCH,
            null,
            Instant.now(),
            null,
            null,
            null
        );

        final Notification notification = Notification.create();
        delivery.validate(notification);
        if (notification.hasErrors()) {
            throw NotificationException.with(notification.getErrors());
        }
        return delivery;
    }

    public static Delivery reconstitute(
        final DeliveryId id,
        final UUID orderId,
        final DeliveryAddressSnapshot address,
        final CustomerContactSnapshot contact,
        final UUID courierId,
        final DeliveryStatus status,
        final String failureReason,
        final Instant openedAt,
        final Instant dispatchedAt,
        final Instant deliveredAt,
        final Instant failedAt
    ) {
        return new Delivery(
            id,
            orderId,
            address,
            contact,
            courierId,
            status,
            failureReason,
            openedAt,
            dispatchedAt,
            deliveredAt,
            failedAt
        );
    }

    /**
     * Despacha (ou reespacha) a entrega: {@code AWAITING_DISPATCH}/{@code FAILED → EN_ROUTE}, vinculando o
     * entregador e carimbando {@code dispatchedAt}. O {@code courierId} chega já validado como ativo pelo
     * caso de uso.
     *
     * @throws DomainException quando a entrega não está aguardando despacho nem em falha
     *                         ({@code delivery.transition.invalid}).
     */
    public void dispatch(final UUID courierId) {
        if (status != DeliveryStatus.AWAITING_DISPATCH && status != DeliveryStatus.FAILED) {
            throw DomainException.with(ErrorMessage.of(DeliveryErrorCodes.DELIVERY_TRANSITION_INVALID, "Só uma entrega aguardando despacho ou em falha pode ser despachada."));
        }
        this.courierId = Objects.requireNonNull(courierId, "courierId");
        this.status = DeliveryStatus.EN_ROUTE;
        this.failureReason = null;
        this.dispatchedAt = Instant.now();
    }

    /**
     * Confirma a conclusão da entrega: {@code EN_ROUTE → DELIVERED}, carimbando {@code deliveredAt}. O
     * sinal de avanço do pedido (best-effort) é emitido pelo caso de uso, não pelo domínio.
     *
     * @throws DomainException quando a entrega não está em rota ({@code delivery.transition.invalid}).
     */
    public void confirmDelivery() {
        if (status != DeliveryStatus.EN_ROUTE) {
            throw DomainException.with(ErrorMessage.of(
                DeliveryErrorCodes.DELIVERY_TRANSITION_INVALID,
                "Só uma entrega em rota pode ser concluída."));
        }
        this.status = DeliveryStatus.DELIVERED;
        this.deliveredAt = Instant.now();
    }

    /**
     * Registra uma tentativa mal-sucedida: {@code EN_ROUTE → FAILED}, com o motivo, carimbando
     * {@code failedAt}. Não emite o sinal de conclusão.
     *
     * @throws DomainException quando a entrega não está em rota ({@code delivery.transition.invalid}) ou
     *                         o motivo está vazio ({@code delivery.fail.reason_required}).
     */
    public void fail(final String reason) {
        if (status != DeliveryStatus.EN_ROUTE) {
            throw DomainException.with(ErrorMessage.of(
                DeliveryErrorCodes.DELIVERY_TRANSITION_INVALID,
                "Só uma entrega em rota pode falhar."));
        }
        if (reason == null || reason.isBlank()) {
            throw DomainException.with(ErrorMessage.of(
                DeliveryErrorCodes.DELIVERY_FAIL_REASON_REQUIRED, "Motivo da falha é obrigatório.", "reason"));
        }
        this.status = DeliveryStatus.FAILED;
        this.failureReason = reason.trim();
        this.failedAt = Instant.now();
    }

    @Override
    public void validate(final ValidationHandler handler) {
        new DeliveryValidator(this, handler).validate();
    }

    public UUID getOrderId() {
        return orderId;
    }

    public DeliveryAddressSnapshot getAddress() {
        return address;
    }

    public CustomerContactSnapshot getContact() {
        return contact;
    }

    public UUID getCourierId() {
        return courierId;
    }

    public DeliveryStatus getStatus() {
        return status;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public Instant getOpenedAt() {
        return openedAt;
    }

    public Instant getDispatchedAt() {
        return dispatchedAt;
    }

    public Instant getDeliveredAt() {
        return deliveredAt;
    }

    public Instant getFailedAt() {
        return failedAt;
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
