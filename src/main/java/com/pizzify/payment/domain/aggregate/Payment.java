package com.pizzify.payment.domain.aggregate;

import com.pizzify.payment.domain.enums.PaymentErrorCodes;
import com.pizzify.payment.domain.enums.PaymentMethod;
import com.pizzify.payment.domain.enums.PaymentStatus;
import com.pizzify.payment.domain.validator.PaymentValidator;
import com.pizzify.payment.domain.valueobject.Money;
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
 * Liquidação financeira de um pedido. Guarda um snapshot imutável do valor líquido ({@code amount}) e da
 * forma ({@code method}), copiado no registro; só {@code status}, {@code failureReason},
 * {@code refundReason} e os marcos de tempo evoluem. Ciclo {@code PENDING → PAID}, com desvio
 * {@code PENDING → FAILED}, retentativa {@code FAILED → PENDING} e estorno {@code PAID → REFUNDED}. Um
 * pagamento por pedido. É <b>ortogonal</b> ao pedido: não escreve/sinaliza o {@code order}.
 */
public final class Payment extends AggregateRoot<PaymentId> {

    private final UUID orderId;
    private final Money amount;
    private final PaymentMethod method;
    private PaymentStatus status;
    private String failureReason;
    private String refundReason;
    private final Instant registeredAt;
    private Instant paidAt;
    private Instant failedAt;
    private Instant refundedAt;

    private Payment(
        final PaymentId id,
        final UUID orderId,
        final Money amount,
        final PaymentMethod method,
        final PaymentStatus status,
        final String failureReason,
        final String refundReason,
        final Instant registeredAt,
        final Instant paidAt,
        final Instant failedAt,
        final Instant refundedAt
    ) {
        super(id);
        this.orderId = orderId;
        this.amount = amount;
        this.method = method;
        this.status = status;
        this.failureReason = failureReason;
        this.refundReason = refundReason;
        this.registeredAt = registeredAt;
        this.paidAt = paidAt;
        this.failedAt = failedAt;
        this.refundedAt = refundedAt;
    }

    /**
     * Registra um pagamento {@code PENDING} válido: guarda o snapshot (valor líquido já resolvido + forma),
     * carimba {@code registeredAt} e valida ({@link PaymentValidator}), acumulando as violações num
     * {@link Notification}.
     *
     * @throws DomainException quando o pagamento é inválido.
     */
    public static Payment register(final UUID orderId, final Money amount, final PaymentMethod method) {
        final Payment payment = new Payment(
            PaymentId.newId(),
            orderId,
            amount,
            method,
            PaymentStatus.PENDING,
            null,
            null,
            Instant.now(),
            null,
            null,
            null
        );

        final Notification notification = Notification.create();
        payment.validate(notification);
        if (notification.hasErrors()) {
            throw NotificationException.with(notification.getErrors());
        }
        return payment;
    }

    public static Payment reconstitute(
        final PaymentId id,
        final UUID orderId,
        final Money amount,
        final PaymentMethod method,
        final PaymentStatus status,
        final String failureReason,
        final String refundReason,
        final Instant registeredAt,
        final Instant paidAt,
        final Instant failedAt,
        final Instant refundedAt
    ) {
        return new Payment(
            id,
            orderId,
            amount,
            method,
            status,
            failureReason,
            refundReason,
            registeredAt,
            paidAt,
            failedAt,
            refundedAt
        );
    }

    /**
     * Confirma o pagamento: {@code PENDING → PAID}, carimbando {@code paidAt}.
     *
     * @throws DomainException quando o pagamento não está {@code PENDING} ({@code payment.transition.invalid}).
     */
    public void confirm() {
        if (status != PaymentStatus.PENDING) {
            throw DomainException.with(ErrorMessage.of(
                PaymentErrorCodes.PAYMENT_TRANSITION_INVALID, "Só um pagamento pendente pode ser confirmado."));
        }
        this.status = PaymentStatus.PAID;
        this.paidAt = Instant.now();
    }

    /**
     * Registra uma falha: {@code PENDING → FAILED}, com o motivo, carimbando {@code failedAt}.
     *
     * @throws DomainException quando o pagamento não está {@code PENDING} ({@code payment.transition.invalid})
     *                         ou o motivo está vazio ({@code payment.fail.reason_required}).
     */
    public void fail(final String reason) {
        if (status != PaymentStatus.PENDING) {
            throw DomainException.with(ErrorMessage.of(
                PaymentErrorCodes.PAYMENT_TRANSITION_INVALID, "Só um pagamento pendente pode falhar."));
        }
        if (reason == null || reason.isBlank()) {
            throw DomainException.with(ErrorMessage.of(
                PaymentErrorCodes.PAYMENT_FAIL_REASON_REQUIRED, "Motivo da falha é obrigatório.", "reason"));
        }
        this.status = PaymentStatus.FAILED;
        this.failureReason = reason.trim();
        this.failedAt = Instant.now();
    }

    /**
     * Retenta um pagamento que falhou: {@code FAILED → PENDING}, limpando o motivo. Reaproveita o
     * <b>mesmo</b> pagamento (não cria outro).
     *
     * @throws DomainException quando o pagamento não está {@code FAILED} ({@code payment.transition.invalid}).
     */
    public void retry() {
        if (status != PaymentStatus.FAILED) {
            throw DomainException.with(ErrorMessage.of(
                PaymentErrorCodes.PAYMENT_TRANSITION_INVALID, "Só um pagamento em falha pode ser retentado."));
        }
        this.status = PaymentStatus.PENDING;
        this.failureReason = null;
    }

    /**
     * Estorna um pagamento pago: {@code PAID → REFUNDED}, com o motivo, carimbando {@code refundedAt}. Não
     * consulta o {@code order} (ortogonalidade, PAY-REFUND-001).
     *
     * @throws DomainException quando o pagamento não está {@code PAID} ({@code payment.transition.invalid})
     *                         ou o motivo está vazio ({@code payment.refund.reason_required}).
     */
    public void refund(final String reason) {
        if (status != PaymentStatus.PAID) {
            throw DomainException.with(ErrorMessage.of(
                PaymentErrorCodes.PAYMENT_TRANSITION_INVALID, "Só um pagamento pago pode ser estornado."));
        }
        if (reason == null || reason.isBlank()) {
            throw DomainException.with(ErrorMessage.of(
                PaymentErrorCodes.PAYMENT_REFUND_REASON_REQUIRED, "Motivo do estorno é obrigatório.", "reason"));
        }
        this.status = PaymentStatus.REFUNDED;
        this.refundReason = reason.trim();
        this.refundedAt = Instant.now();
    }

    @Override
    public void validate(final ValidationHandler handler) {
        new PaymentValidator(this, handler).validate();
    }

    public UUID getOrderId() {
        return orderId;
    }

    public Money getAmount() {
        return amount;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public String getRefundReason() {
        return refundReason;
    }

    public Instant getRegisteredAt() {
        return registeredAt;
    }

    public Instant getPaidAt() {
        return paidAt;
    }

    public Instant getFailedAt() {
        return failedAt;
    }

    public Instant getRefundedAt() {
        return refundedAt;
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
