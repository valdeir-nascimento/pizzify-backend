package com.pizzify.application.kitchen.get;

import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.kitchen.application.retrieve.get.GetKitchenTicketByIdQuery;
import com.pizzify.kitchen.application.retrieve.get.GetKitchenTicketByIdUseCaseImpl;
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
@DisplayName("GetKitchenTicketByIdUseCase")
class GetKitchenTicketByIdUseCaseTest {

    @Mock
    KitchenTicketPersistenceGateway persistence;

    GetKitchenTicketByIdUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetKitchenTicketByIdUseCaseImpl(persistence);
    }

    @Test
    @DisplayName("Returns the ticket when it exists")
    void givenExistingTicket_whenGetting_thenReturnSuccess() {
        KitchenTicket ticket = aQueuedTicket().build();
        when(persistence.findById(any())).thenReturn(Optional.of(ticket));

        Result<KitchenTicketResponse> result = useCase.execute(new GetKitchenTicketByIdQuery(ticket.getId().getValue()));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().id()).isEqualTo(ticket.getId().getValue());
    }

    @Test
    @DisplayName("Returns NOT_FOUND when the ticket does not exist")
    void givenMissingTicket_whenGetting_thenReturnNotFound() {
        when(persistence.findById(any())).thenReturn(Optional.empty());

        Result<KitchenTicketResponse> result = useCase.execute(new GetKitchenTicketByIdQuery(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(result.error().code()).isEqualTo(KitchenErrorCodes.KITCHEN_TICKET_NOT_FOUND.code());
    }
}
