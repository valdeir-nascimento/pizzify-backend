package com.pizzify.application.order.advance;

import com.pizzify.order.application.advance.AdvanceOrderStatusCommand;
import com.pizzify.order.application.advance.AdvanceOrderStatusUseCaseImpl;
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
@DisplayName("AdvanceOrderStatusUseCase")
class AdvanceOrderStatusUseCaseTest {

    @Mock
    OrderPersistenceGateway orderPersistence;

    AdvanceOrderStatusUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new AdvanceOrderStatusUseCaseImpl(orderPersistence);
    }

    @Test
    @DisplayName("Returns NOT_FOUND when the order does not exist")
    void givenMissingOrder_whenAdvancing_thenReturnNotFound() {
        when(orderPersistence.findById(any())).thenReturn(Optional.empty());

        Result<OrderResponse> result = useCase.execute(new AdvanceOrderStatusCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        verify(orderPersistence, never()).save(any());
    }

    @Test
    @DisplayName("Advances a received order to PREPARING and persists")
    void givenReceivedOrder_whenAdvancing_thenPreparingAndSaved() {
        when(orderPersistence.findById(any()))
            .thenReturn(Optional.of(aDeliveryOrder().withStatus(OrderStatus.RECEIVED).build()));

        Result<OrderResponse> result = useCase.execute(new AdvanceOrderStatusCommand(UUID.randomUUID()));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().status()).isEqualTo(OrderStatus.PREPARING.name());
        verify(orderPersistence).save(any());
    }

    @Test
    @DisplayName("Rejects advancing a terminal order with CONFLICT")
    void givenDeliveredOrder_whenAdvancing_thenReturnConflict() {
        when(orderPersistence.findById(any()))
            .thenReturn(Optional.of(aDeliveryOrder().withStatus(OrderStatus.DELIVERED).build()));

        Result<OrderResponse> result = useCase.execute(new AdvanceOrderStatusCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(OrderErrorCodes.ORDER_TRANSITION_INVALID.code());
        verify(orderPersistence, never()).save(any());
    }
}
