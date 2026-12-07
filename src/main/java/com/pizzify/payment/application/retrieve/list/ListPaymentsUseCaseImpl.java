package com.pizzify.payment.application.retrieve.list;

import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.payment.domain.aggregate.Payment;
import com.pizzify.payment.domain.gateway.PaymentQueryGateway;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListPaymentsUseCaseImpl implements ListPaymentsUseCase {

    private final PaymentQueryGateway paymentQuery;

    @Override
    @Transactional(readOnly = true)
    public Result<PageResult<PaymentResponse>> execute(final ListPaymentsQuery query) {
        final int page = Math.max(query.page(), 0);
        final int size = query.size() <= 0 ? 20 : Math.min(query.size(), 100);

        final List<Payment> payments = paymentQuery.findAll(query.status(), query.method(), page, size);
        final long total = paymentQuery.count(query.status(), query.method());

        final List<PaymentResponse> content = payments.stream().map(PaymentResponse::from).toList();

        return Result.success(PageResult.of(content, page, size, total));
    }
}
