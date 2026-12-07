package com.pizzify.application.payment.getbyorder;

import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.payment.application.retrieve.getbyorder.GetPaymentByOrderQuery;
import com.pizzify.payment.application.retrieve.getbyorder.GetPaymentByOrderUseCaseImpl;
import com.pizzify.payment.domain.gateway.PaymentPersistenceGateway;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static com.pizzify.payment.support.PaymentTestDataBuilder.aPaidPayment;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetPaymentByOrderUseCase")
class GetPaymentByOrderUseCaseTest {

    @Mock
    PaymentPersistenceGateway persistence;

    GetPaymentByOrderUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetPaymentByOrderUseCaseImpl(persistence);
    }

    @Test
    @DisplayName("Returns the payment of the order when it exists (answers 'is it paid?')")
    void givenExisting_whenGettingByOrder_thenSuccess() {
        when(persistence.findByOrderId(any())).thenReturn(Optional.of(aPaidPayment().build()));

        Result<PaymentResponse> result = useCase.execute(new GetPaymentByOrderQuery(UUID.randomUUID()));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().status()).isEqualTo("PAID");
    }

    @Test
    @DisplayName("Returns NOT_FOUND when the order has no payment")
    void givenMissing_whenGettingByOrder_thenNotFound() {
        when(persistence.findByOrderId(any())).thenReturn(Optional.empty());

        Result<PaymentResponse> result = useCase.execute(new GetPaymentByOrderQuery(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
    }
}
