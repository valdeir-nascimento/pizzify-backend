package com.pizzify.payment.application.retrieve.getbyorder;

import com.pizzify.payment.application.common.PaymentRefusals;
import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.payment.domain.gateway.PaymentPersistenceGateway;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Responde "o pedido X está pago?" sem tocar o {@code order} (ortogonalidade, FR-017): consulta o
 * pagamento pelo id do pedido.
 */
@Service
@RequiredArgsConstructor
public class GetPaymentByOrderUseCaseImpl implements GetPaymentByOrderUseCase {

    private final PaymentPersistenceGateway persistence;

    @Override
    @Transactional(readOnly = true)
    public Result<PaymentResponse> execute(final GetPaymentByOrderQuery query) {
        return persistence.findByOrderId(query.orderId())
            .map(payment -> Result.success(PaymentResponse.from(payment)))
            .orElseGet(() -> Result.failure(PaymentRefusals.paymentNotFound()));
    }
}
