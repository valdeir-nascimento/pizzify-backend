package com.pizzify.application.payment.list;

import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.payment.application.retrieve.list.ListPaymentsQuery;
import com.pizzify.payment.application.retrieve.list.ListPaymentsUseCaseImpl;
import com.pizzify.payment.domain.enums.PaymentMethod;
import com.pizzify.payment.domain.enums.PaymentStatus;
import com.pizzify.payment.domain.gateway.PaymentQueryGateway;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static com.pizzify.payment.support.PaymentTestDataBuilder.aPendingPayment;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ListPaymentsUseCase")
class ListPaymentsUseCaseTest {

    @Mock
    PaymentQueryGateway paymentQuery;

    ListPaymentsUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new ListPaymentsUseCaseImpl(paymentQuery);
    }

    @Test
    @DisplayName("Lists payments honoring the status/method filters and pagination")
    void givenFilters_whenListing_thenPaged() {
        when(paymentQuery.findAll(eq(PaymentStatus.PENDING), eq(PaymentMethod.PIX), eq(0), eq(20)))
            .thenReturn(List.of(aPendingPayment().withMethod(PaymentMethod.PIX).build()));
        when(paymentQuery.count(eq(PaymentStatus.PENDING), eq(PaymentMethod.PIX))).thenReturn(1L);

        Result<PageResult<PaymentResponse>> result =
            useCase.execute(new ListPaymentsQuery(0, 20, PaymentStatus.PENDING, PaymentMethod.PIX));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().content()).hasSize(1);
        assertThat(result.value().totalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("Returns an empty page when no payment matches the filter")
    void givenNoMatch_whenListing_thenEmpty() {
        when(paymentQuery.findAll(eq(PaymentStatus.REFUNDED), eq(null), eq(0), eq(20))).thenReturn(List.of());
        when(paymentQuery.count(eq(PaymentStatus.REFUNDED), eq(null))).thenReturn(0L);

        Result<PageResult<PaymentResponse>> result =
            useCase.execute(new ListPaymentsQuery(0, 20, PaymentStatus.REFUNDED, null));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().content()).isEmpty();
        assertThat(result.value().totalElements()).isZero();
    }
}
