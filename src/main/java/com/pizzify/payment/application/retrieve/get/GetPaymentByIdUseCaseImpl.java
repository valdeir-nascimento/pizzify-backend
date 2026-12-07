package com.pizzify.payment.application.retrieve.get;

import com.pizzify.payment.application.common.PaymentRefusals;
import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.payment.domain.aggregate.PaymentId;
import com.pizzify.payment.domain.gateway.PaymentPersistenceGateway;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GetPaymentByIdUseCaseImpl implements GetPaymentByIdUseCase {

    private final PaymentPersistenceGateway persistence;

    @Override
    @Transactional(readOnly = true)
    public Result<PaymentResponse> execute(final GetPaymentByIdQuery query) {
        return persistence.findById(PaymentId.of(query.id()))
            .map(payment -> Result.success(PaymentResponse.from(payment)))
            .orElseGet(() -> Result.failure(PaymentRefusals.paymentNotFound()));
    }
}
