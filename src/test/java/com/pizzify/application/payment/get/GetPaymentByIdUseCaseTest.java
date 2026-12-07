package com.pizzify.application.payment.get;

import com.pizzify.payment.application.common.PaymentResponse;
import com.pizzify.payment.application.retrieve.get.GetPaymentByIdQuery;
import com.pizzify.payment.application.retrieve.get.GetPaymentByIdUseCaseImpl;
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
@DisplayName("GetPaymentByIdUseCase")
class GetPaymentByIdUseCaseTest {

    @Mock
    PaymentPersistenceGateway persistence;

    GetPaymentByIdUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetPaymentByIdUseCaseImpl(persistence);
    }

    @Test
    @DisplayName("Returns the payment when it exists")
    void givenExisting_whenGettingById_thenSuccess() {
        when(persistence.findById(any())).thenReturn(Optional.of(aPaidPayment().build()));

        Result<PaymentResponse> result = useCase.execute(new GetPaymentByIdQuery(UUID.randomUUID()));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().status()).isEqualTo("PAID");
    }

    @Test
    @DisplayName("Returns NOT_FOUND when the payment does not exist")
    void givenMissing_whenGettingById_thenNotFound() {
        when(persistence.findById(any())).thenReturn(Optional.empty());

        Result<PaymentResponse> result = useCase.execute(new GetPaymentByIdQuery(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
    }
}
