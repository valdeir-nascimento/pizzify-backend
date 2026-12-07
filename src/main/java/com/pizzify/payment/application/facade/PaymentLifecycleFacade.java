package com.pizzify.payment.application.facade;

import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.payment.application.confirm.ConfirmPaymentCommand;
import com.pizzify.payment.application.fail.FailPaymentCommand;
import com.pizzify.payment.application.refund.RefundPaymentCommand;
import com.pizzify.payment.application.register.RegisterPaymentCommand;
import com.pizzify.payment.application.retry.RetryPaymentCommand;
import com.pizzify.shared.application.Result;

/**
 * Porta estreita do <b>ciclo de vida</b> do pagamento (lado de escrita/CQRS): registrar e conduzir as
 * transições de status (confirmar, falhar, retentar, estornar). Segregada da consulta
 * ({@link PaymentLookupFacade}) por responsabilidade (ISP), espelhando a segregação do {@code order}
 * ({@code OrderProgressionFacade}/{@code OrderLookupFacade}).
 */
public interface PaymentLifecycleFacade {

    Result<PaymentResponse> register(RegisterPaymentCommand command);

    Result<PaymentResponse> confirm(ConfirmPaymentCommand command);

    Result<PaymentResponse> fail(FailPaymentCommand command);

    Result<PaymentResponse> retry(RetryPaymentCommand command);

    Result<PaymentResponse> refund(RefundPaymentCommand command);
}
