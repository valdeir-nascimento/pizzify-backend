package com.pizzify.notification.domain.aggregate;

import com.pizzify.notification.domain.enums.NotificationChannel;
import com.pizzify.notification.domain.enums.NotificationErrorCodes;
import com.pizzify.notification.domain.enums.NotificationEvent;
import com.pizzify.notification.domain.enums.NotificationStatus;
import com.pizzify.notification.domain.validator.NotificationValidator;
import com.pizzify.notification.domain.valueobject.Recipient;
import com.pizzify.shared.domain.common.AggregateRoot;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.exception.NotificationException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import com.pizzify.shared.domain.validation.ValidationHandler;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Aviso enviado ao cliente sobre um evento do ciclo de vida do seu pedido. Guarda um <b>snapshot</b>
 * imutável do destinatário ({@code recipient}), do canal ({@code channel}), do evento ({@code event}) e do
 * conteúdo ({@code content}); só {@code status}, {@code attemptCount}, {@code lastFailureReason} e os
 * marcos de tempo evoluem. Ciclo {@code PENDING → SENT}, com desvio {@code PENDING → FAILED} e retentativa
 * {@code FAILED → SENT}/{@code FAILED → FAILED}; {@code SENT} é terminal. É consumidor-folha e
 * <b>ortogonal</b>: não escreve/sinaliza o {@code order}/{@code customer} (NOT-ORTH-001).
 */
public final class Notification extends AggregateRoot<NotificationId> {

    private final UUID orderId;
    private final UUID customerId;
    private final Recipient recipient;
    private final NotificationChannel channel;
    private final NotificationEvent event;
    private final String content;
    private NotificationStatus status;
    private int attemptCount;
    private String lastFailureReason;
    private final Instant createdAt;
    private Instant updatedAt;
    private Instant lastAttemptAt;

    private Notification(
        final NotificationId id,
        final UUID orderId,
        final UUID customerId,
        final Recipient recipient,
        final NotificationChannel channel,
        final NotificationEvent event,
        final String content,
        final NotificationStatus status,
        final int attemptCount,
        final String lastFailureReason,
        final Instant createdAt,
        final Instant updatedAt,
        final Instant lastAttemptAt
    ) {
        super(id);
        this.orderId = orderId;
        this.customerId = customerId;
        this.recipient = recipient;
        this.channel = channel;
        this.event = event;
        this.content = content;
        this.status = status;
        this.attemptCount = attemptCount;
        this.lastFailureReason = lastFailureReason;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.lastAttemptAt = lastAttemptAt;
    }

    /**
     * Cria um aviso {@code PENDING} válido: guarda o snapshot (destinatário/canal/evento/conteúdo),
     * zera as tentativas, carimba {@code createdAt}/{@code updatedAt} e valida
     * ({@link NotificationValidator}), acumulando as violações num {@code Notification} (handler).
     *
     * @throws DomainException quando o aviso é inválido.
     */
    public static Notification create(
        final UUID orderId,
        final UUID customerId,
        final Recipient recipient,
        final NotificationChannel channel,
        final NotificationEvent event,
        final String content
    ) {
        final Instant now = Instant.now();
        final Notification notification = new Notification(
            NotificationId.newId(),
            orderId,
            customerId,
            recipient,
            channel,
            event,
            content,
            NotificationStatus.PENDING,
            0,
            null,
            now,
            now,
            null
        );

        final com.pizzify.shared.domain.validation.handler.Notification handler =
            com.pizzify.shared.domain.validation.handler.Notification.create();
        notification.validate(handler);
        if (handler.hasErrors()) {
            throw NotificationException.with(handler.getErrors());
        }
        return notification;
    }

    public static Notification reconstitute(
        final NotificationId id,
        final UUID orderId,
        final UUID customerId,
        final Recipient recipient,
        final NotificationChannel channel,
        final NotificationEvent event,
        final String content,
        final NotificationStatus status,
        final int attemptCount,
        final String lastFailureReason,
        final Instant createdAt,
        final Instant updatedAt,
        final Instant lastAttemptAt
    ) {
        return new Notification(
            id,
            orderId,
            customerId,
            recipient,
            channel,
            event,
            content,
            status,
            attemptCount,
            lastFailureReason,
            createdAt,
            updatedAt,
            lastAttemptAt
        );
    }

    /**
     * Marca o aviso como enviado: {@code PENDING}/{@code FAILED → SENT}, incrementa as tentativas e
     * carimba {@code lastAttemptAt}. Limpa o motivo da última falha.
     *
     * @throws DomainException quando o aviso já está {@code SENT} ({@code notification.already_sent}).
     */
    public void markSent() {
        ensureNotSent();
        this.status = NotificationStatus.SENT;
        this.lastFailureReason = null;
        registerAttempt();
    }

    /**
     * Marca uma falha de envio: {@code PENDING}/{@code FAILED → FAILED}, grava o motivo, incrementa as
     * tentativas e carimba {@code lastAttemptAt}. Estado não-terminal (permite retentativa).
     *
     * @throws DomainException quando o aviso já está {@code SENT} ({@code notification.already_sent}).
     */
    public void markFailed(final String reason) {
        ensureNotSent();
        this.status = NotificationStatus.FAILED;
        this.lastFailureReason = reason == null || reason.isBlank() ? "Falha ao enviar o aviso." : reason.trim();
        registerAttempt();
    }

    /**
     * Garante que o aviso pode ser retentado (não está no estado terminal {@code SENT}).
     *
     * @throws DomainException quando o aviso já está {@code SENT} ({@code notification.already_sent}).
     */
    public void ensureRetryable() {
        ensureNotSent();
    }

    private void ensureNotSent() {
        if (status == NotificationStatus.SENT) {
            throw DomainException.with(ErrorMessage.of(
                NotificationErrorCodes.NOTIFICATION_ALREADY_SENT,
                "O aviso já foi enviado e não pode ser reenviado."));
        }
    }

    private void registerAttempt() {
        final Instant now = Instant.now();
        this.attemptCount += 1;
        this.lastAttemptAt = now;
        this.updatedAt = now;
    }

    @Override
    public void validate(final ValidationHandler handler) {
        new NotificationValidator(this, handler).validate();
    }

    public UUID getOrderId() {
        return orderId;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public Recipient getRecipient() {
        return recipient;
    }

    public NotificationChannel getChannel() {
        return channel;
    }

    public NotificationEvent getEvent() {
        return event;
    }

    public String getContent() {
        return content;
    }

    public NotificationStatus getStatus() {
        return status;
    }

    public int getAttemptCount() {
        return attemptCount;
    }

    public String getLastFailureReason() {
        return lastFailureReason;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Instant getLastAttemptAt() {
        return lastAttemptAt;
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
