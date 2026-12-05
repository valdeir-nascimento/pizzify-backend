package com.pizzify.application.order.cancel;

import com.pizzify.order.application.cancel.CancelOrderCommand;
import com.pizzify.order.application.cancel.CancelOrderUseCaseImpl;
import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.order.domain.enums.OrderErrorCodes;
import com.pizzify.order.domain.enums.OrderStatus;
import com.pizzify.order.domain.gateway.OrderPersistenceGateway;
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

import static com.pizzify.order.support.OrderTestDataBuilder.aDeliveryOrder;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CancelOrderUseCase")
class CancelOrderUseCaseTest {

    @Mock
    OrderPersistenceGateway orderPersistence;

    CancelOrderUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new CancelOrderUseCaseImpl(orderPersistence);
    }

    @Test
    @DisplayName("Returns NOT_FOUND when the order does not exist")
    void givenMissingOrder_whenCancelling_thenReturnNotFound() {
        when(orderPersistence.findById(any())).thenReturn(Optional.empty());

        Result<OrderResponse> result = useCase.execute(new CancelOrderCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        verify(orderPersistence, never()).save(any());
    }

    @Test
    @DisplayName("Cancels a received order and persists")
    void givenReceivedOrder_whenCancelling_thenCancelledAndSaved() {
        when(orderPersistence.findById(any()))
            .thenReturn(Optional.of(aDeliveryOrder().withStatus(OrderStatus.RECEIVED).build()));

        Result<OrderResponse> result = useCase.execute(new CancelOrderCommand(UUID.randomUUID()));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().status()).isEqualTo(OrderStatus.CANCELLED.name());
        verify(orderPersistence).save(any());
    }

    @Test
    @DisplayName("Rejects cancelling outside the window with CONFLICT")
    void givenDeliveredOrder_whenCancelling_thenReturnConflict() {
        when(orderPersistence.findById(any()))
            .thenReturn(Optional.of(aDeliveryOrder().withStatus(OrderStatus.DELIVERED).build()));

        Result<OrderResponse> result = useCase.execute(new CancelOrderCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(OrderErrorCodes.ORDER_CANCEL_NOT_ALLOWED.code());
        verify(orderPersistence, never()).save(any());
    }
}
