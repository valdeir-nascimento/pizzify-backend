package com.pizzify.application.order.get;

import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.order.application.retrieve.get.GetOrderByIdQuery;
import com.pizzify.order.application.retrieve.get.GetOrderByIdUseCaseImpl;
import com.pizzify.order.domain.aggregate.Order;
import com.pizzify.order.domain.enums.OrderErrorCodes;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetOrderByIdUseCase")
class GetOrderByIdUseCaseTest {

    @Mock
    OrderPersistenceGateway orderPersistence;

    GetOrderByIdUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetOrderByIdUseCaseImpl(orderPersistence);
    }

    @Test
    @DisplayName("Returns the order when it exists")
    void givenExistingOrder_whenGetting_thenReturnSuccess() {
        Order order = aDeliveryOrder().build();
        when(orderPersistence.findById(any())).thenReturn(Optional.of(order));

        Result<OrderResponse> result = useCase.execute(new GetOrderByIdQuery(order.getId().getValue()));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().id()).isEqualTo(order.getId().getValue());
    }

    @Test
    @DisplayName("Returns NOT_FOUND when the order does not exist")
    void givenMissingOrder_whenGetting_thenReturnNotFound() {
        when(orderPersistence.findById(any())).thenReturn(Optional.empty());

        Result<OrderResponse> result = useCase.execute(new GetOrderByIdQuery(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(result.error().code()).isEqualTo(OrderErrorCodes.ORDER_NOT_FOUND.code());
    }
}
