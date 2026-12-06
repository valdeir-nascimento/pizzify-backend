package com.pizzify.application.kitchen.getbyorder;

import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.kitchen.application.retrieve.get.GetKitchenTicketByOrderQuery;
import com.pizzify.kitchen.application.retrieve.get.GetKitchenTicketByOrderUseCaseImpl;
import com.pizzify.kitchen.domain.aggregate.KitchenTicket;
import com.pizzify.kitchen.domain.enums.KitchenErrorCodes;
import com.pizzify.kitchen.domain.gateway.KitchenTicketPersistenceGateway;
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

import static com.pizzify.kitchen.support.KitchenTicketTestDataBuilder.aQueuedTicket;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetKitchenTicketByOrderUseCase")
class GetKitchenTicketByOrderUseCaseTest {

    @Mock
    KitchenTicketPersistenceGateway persistence;

    GetKitchenTicketByOrderUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetKitchenTicketByOrderUseCaseImpl(persistence);
    }

    @Test
    @DisplayName("Returns the ticket of a given order")
    void givenExistingTicket_whenGettingByOrder_thenReturnSuccess() {
        UUID orderId = UUID.randomUUID();
        KitchenTicket ticket = aQueuedTicket().withOrderId(orderId).build();
        when(persistence.findByOrderId(any())).thenReturn(Optional.of(ticket));

        Result<KitchenTicketResponse> result = useCase.execute(new GetKitchenTicketByOrderQuery(orderId));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().orderId()).isEqualTo(orderId);
    }

    @Test
    @DisplayName("Returns NOT_FOUND when the order has no ticket")
    void givenNoTicketForOrder_whenGettingByOrder_thenReturnNotFound() {
        when(persistence.findByOrderId(any())).thenReturn(Optional.empty());

        Result<KitchenTicketResponse> result = useCase.execute(new GetKitchenTicketByOrderQuery(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(result.error().code()).isEqualTo(KitchenErrorCodes.KITCHEN_TICKET_NOT_FOUND.code());
    }
}
