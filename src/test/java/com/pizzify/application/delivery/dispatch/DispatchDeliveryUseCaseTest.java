package com.pizzify.application.delivery.dispatch;

import com.pizzify.delivery.application.common.DeliveryResponse;
import com.pizzify.delivery.application.dispatch.DispatchDeliveryCommand;
import com.pizzify.delivery.application.dispatch.DispatchDeliveryUseCaseImpl;
import com.pizzify.delivery.domain.enums.DeliveryErrorCodes;
import com.pizzify.delivery.domain.enums.DeliveryStatus;
import com.pizzify.delivery.domain.gateway.CourierPersistenceGateway;
import com.pizzify.delivery.domain.gateway.DeliveryPersistenceGateway;
import com.pizzify.delivery.domain.service.CourierAssignmentService;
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

import static com.pizzify.delivery.support.CourierTestDataBuilder.anActiveCourier;
import static com.pizzify.delivery.support.CourierTestDataBuilder.anInactiveCourier;
import static com.pizzify.delivery.support.DeliveryTestDataBuilder.aFailedDelivery;
import static com.pizzify.delivery.support.DeliveryTestDataBuilder.anAwaitingDispatchDelivery;
import static com.pizzify.delivery.support.DeliveryTestDataBuilder.anEnRouteDelivery;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("DispatchDeliveryUseCase")
class DispatchDeliveryUseCaseTest {

    @Mock
    DeliveryPersistenceGateway persistence;

    @Mock
    CourierPersistenceGateway couriers;

    DispatchDeliveryUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new DispatchDeliveryUseCaseImpl(persistence, new CourierAssignmentService(couriers));
    }

    @Test
    @DisplayName("Returns NOT_FOUND when the delivery does not exist")
    void givenMissingDelivery_whenDispatching_thenReturnNotFound() {
        when(persistence.findById(any())).thenReturn(Optional.empty());

        Result<DeliveryResponse> result =
            useCase.execute(new DispatchDeliveryCommand(UUID.randomUUID(), UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Dispatches AWAITING_DISPATCH to EN_ROUTE with an active courier")
    void givenAwaitingDeliveryAndActiveCourier_whenDispatching_thenEnRoute() {
        UUID courierId = UUID.randomUUID();
        when(persistence.findById(any())).thenReturn(Optional.of(anAwaitingDispatchDelivery().build()));
        when(couriers.findById(any())).thenReturn(Optional.of(anActiveCourier().build()));

        Result<DeliveryResponse> result =
            useCase.execute(new DispatchDeliveryCommand(UUID.randomUUID(), courierId));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().status()).isEqualTo(DeliveryStatus.EN_ROUTE.name());
        assertThat(result.value().courierId()).isEqualTo(courierId);
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("Redispatches a FAILED delivery (same operation)")
    void givenFailedDelivery_whenDispatching_thenEnRoute() {
        when(persistence.findById(any())).thenReturn(Optional.of(aFailedDelivery().build()));
        when(couriers.findById(any())).thenReturn(Optional.of(anActiveCourier().build()));

        Result<DeliveryResponse> result =
            useCase.execute(new DispatchDeliveryCommand(UUID.randomUUID(), UUID.randomUUID()));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().status()).isEqualTo(DeliveryStatus.EN_ROUTE.name());
        assertThat(result.value().failureReason()).isNull();
    }

    @Test
    @DisplayName("Rejects with courier.not_found when the courier does not exist")
    void givenMissingCourier_whenDispatching_thenReturnValidation() {
        when(persistence.findById(any())).thenReturn(Optional.of(anAwaitingDispatchDelivery().build()));
        when(couriers.findById(any())).thenReturn(Optional.empty());

        Result<DeliveryResponse> result =
            useCase.execute(new DispatchDeliveryCommand(UUID.randomUUID(), UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("courierId");
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects with courier.inactive when the courier is deactivated")
    void givenInactiveCourier_whenDispatching_thenReturnValidation() {
        when(persistence.findById(any())).thenReturn(Optional.of(anAwaitingDispatchDelivery().build()));
        when(couriers.findById(any())).thenReturn(Optional.of(anInactiveCourier().build()));

        Result<DeliveryResponse> result =
            useCase.execute(new DispatchDeliveryCommand(UUID.randomUUID(), UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details().get("courierId")).contains("inativo");
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects with CONFLICT when the delivery is already EN_ROUTE")
    void givenEnRouteDelivery_whenDispatching_thenReturnConflict() {
        when(persistence.findById(any())).thenReturn(Optional.of(anEnRouteDelivery().build()));
        when(couriers.findById(any())).thenReturn(Optional.of(anActiveCourier().build()));

        Result<DeliveryResponse> result =
            useCase.execute(new DispatchDeliveryCommand(UUID.randomUUID(), UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(DeliveryErrorCodes.DELIVERY_TRANSITION_INVALID.code());
        verify(persistence, never()).save(any());
    }
}
