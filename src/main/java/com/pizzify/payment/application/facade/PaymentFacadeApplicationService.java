package com.pizzify.payment.application.facade;

import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.payment.application.confirm.ConfirmPaymentCommand;
import com.pizzify.payment.application.confirm.ConfirmPaymentUseCase;
import com.pizzify.payment.application.fail.FailPaymentCommand;
import com.pizzify.payment.application.fail.FailPaymentUseCase;
import com.pizzify.payment.application.refund.RefundPaymentCommand;
import com.pizzify.payment.application.refund.RefundPaymentUseCase;
import com.pizzify.payment.application.register.RegisterPaymentCommand;
import com.pizzify.payment.application.register.RegisterPaymentUseCase;
import com.pizzify.payment.application.retrieve.get.GetPaymentByIdQuery;
import com.pizzify.payment.application.retrieve.get.GetPaymentByIdUseCase;
import com.pizzify.payment.application.retrieve.getbyorder.GetPaymentByOrderQuery;
import com.pizzify.payment.application.retrieve.getbyorder.GetPaymentByOrderUseCase;
import com.pizzify.payment.application.retrieve.list.ListPaymentsQuery;
import com.pizzify.payment.application.retrieve.list.ListPaymentsUseCase;
import com.pizzify.payment.application.retry.RetryPaymentCommand;
import com.pizzify.payment.application.retry.RetryPaymentUseCase;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentFacadeApplicationService implements PaymentFacade {

    private final RegisterPaymentUseCase registerPaymentUseCase;
    private final ConfirmPaymentUseCase confirmPaymentUseCase;
    private final FailPaymentUseCase failPaymentUseCase;
    private final RetryPaymentUseCase retryPaymentUseCase;
    private final RefundPaymentUseCase refundPaymentUseCase;
    private final GetPaymentByIdUseCase getPaymentByIdUseCase;
    private final GetPaymentByOrderUseCase getPaymentByOrderUseCase;
    private final ListPaymentsUseCase listPaymentsUseCase;

    @Override
    public Result<PaymentResponse> register(final RegisterPaymentCommand command) {
        return registerPaymentUseCase.execute(command);
    }

    @Override
    public Result<PaymentResponse> confirm(final ConfirmPaymentCommand command) {
        return confirmPaymentUseCase.execute(command);
    }

    @Override
    public Result<PaymentResponse> fail(final FailPaymentCommand command) {
        return failPaymentUseCase.execute(command);
    }

    @Override
    public Result<PaymentResponse> retry(final RetryPaymentCommand command) {
        return retryPaymentUseCase.execute(command);
    }

    @Override
    public Result<PaymentResponse> refund(final RefundPaymentCommand command) {
        return refundPaymentUseCase.execute(command);
    }

    @Override
    public Result<PaymentResponse> getById(final GetPaymentByIdQuery query) {
        return getPaymentByIdUseCase.execute(query);
    }

    @Override
    public Result<PaymentResponse> getByOrder(final GetPaymentByOrderQuery query) {
        return getPaymentByOrderUseCase.execute(query);
    }

    @Override
    public Result<PageResult<PaymentResponse>> list(final ListPaymentsQuery query) {
        return listPaymentsUseCase.execute(query);
    }
}
