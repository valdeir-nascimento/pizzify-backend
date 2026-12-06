package com.pizzify.application.delivery.register;

import com.pizzify.delivery.application.common.DeliveryResponse;
import com.pizzify.delivery.application.register.RegisterDeliveryCommand;
import com.pizzify.delivery.application.register.RegisterDeliveryUseCaseImpl;
import com.pizzify.delivery.domain.enums.DeliveryErrorCodes;
import com.pizzify.delivery.domain.enums.DeliveryStatus;
import com.pizzify.delivery.domain.gateway.DeliveryPersistenceGateway;
import com.pizzify.delivery.domain.gateway.OrderLookupGateway;
import com.pizzify.delivery.domain.gateway.view.AddressView;
import com.pizzify.delivery.domain.gateway.view.ContactView;
import com.pizzify.delivery.domain.gateway.view.OrderView;
import com.pizzify.delivery.domain.service.DeliveryUniquenessService;
import com.pizzify.delivery.domain.service.OrderLookupService;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("RegisterDeliveryUseCase")
class RegisterDeliveryUseCaseTest {

    @Mock
    DeliveryPersistenceGateway persistence;

    @Mock
    OrderLookupGateway orderLookupGateway;

    RegisterDeliveryUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new RegisterDeliveryUseCaseImpl(
            persistence,
            new OrderLookupService(orderLookupGateway),
            new DeliveryUniquenessService(persistence));
    }

    private OrderView outForDeliveryOrder() {
        return new OrderView(
            "OUT_FOR_DELIVERY",
            "DELIVERY",
            new AddressView("Rua A", "1", null, "Centro", "São Paulo", "SP", "01001-000"),
            new ContactView("Cliente", "11999998888"));
    }

    @Test
    @DisplayName("Registers an AWAITING_DISPATCH delivery copying the order snapshot")
    void givenOutForDeliveryOrder_whenRegistering_thenAwaitingDispatch() {
        when(persistence.existsByOrderId(any())).thenReturn(false);
        when(orderLookupGateway.find(any())).thenReturn(Optional.of(outForDeliveryOrder()));

        Result<DeliveryResponse> result = useCase.execute(new RegisterDeliveryCommand(UUID.randomUUID()));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().status()).isEqualTo(DeliveryStatus.AWAITING_DISPATCH.name());
        assertThat(result.value().address().street()).isEqualTo("Rua A");
        assertThat(result.value().contact().name()).isEqualTo("Cliente");
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("Rejects with CONFLICT when a delivery already exists for the order")
    void givenExistingDelivery_whenRegistering_thenReturnConflict() {
        when(persistence.existsByOrderId(any())).thenReturn(true);

        Result<DeliveryResponse> result = useCase.execute(new RegisterDeliveryCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(DeliveryErrorCodes.DELIVERY_ALREADY_EXISTS.code());
        verify(orderLookupGateway, never()).find(any());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects with order.not_found when the order does not exist")
    void givenMissingOrder_whenRegistering_thenReturnOrderNotFound() {
        when(persistence.existsByOrderId(any())).thenReturn(false);
        when(orderLookupGateway.find(any())).thenReturn(Optional.empty());

        Result<DeliveryResponse> result = useCase.execute(new RegisterDeliveryCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("orderId");
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects a pickup order (not delivery type)")
    void givenPickupOrder_whenRegistering_thenReturnNotDeliveryType() {
        when(persistence.existsByOrderId(any())).thenReturn(false);
        when(orderLookupGateway.find(any())).thenReturn(Optional.of(new OrderView(
            "READY_FOR_PICKUP", "PICKUP", null, new ContactView("Cliente", "11999998888"))));

        Result<DeliveryResponse> result = useCase.execute(new RegisterDeliveryCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details().get("orderId")).contains("entrega");
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects an order that is not yet in the delivery phase")
    void givenOrderNotOutForDelivery_whenRegistering_thenReturnNotReady() {
        when(persistence.existsByOrderId(any())).thenReturn(false);
        when(orderLookupGateway.find(any())).thenReturn(Optional.of(new OrderView(
            "PREPARING", "DELIVERY",
            new AddressView("Rua A", "1", null, "Centro", "São Paulo", "SP", "01001-000"),
            new ContactView("Cliente", "11999998888"))));

        Result<DeliveryResponse> result = useCase.execute(new RegisterDeliveryCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details().get("orderId")).contains("entrega");
        verify(persistence, never()).save(any());
    }
}
