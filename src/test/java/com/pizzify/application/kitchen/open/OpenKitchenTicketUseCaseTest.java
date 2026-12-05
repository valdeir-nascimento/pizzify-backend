package com.pizzify.application.kitchen.open;

import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.kitchen.application.open.OpenKitchenTicketCommand;
import com.pizzify.kitchen.application.open.OpenKitchenTicketUseCaseImpl;
import com.pizzify.kitchen.domain.enums.KitchenErrorCodes;
import com.pizzify.kitchen.domain.enums.ProductionStatus;
import com.pizzify.kitchen.domain.gateway.KitchenTicketPersistenceGateway;
import com.pizzify.kitchen.domain.gateway.OrderLookupGateway;
import com.pizzify.kitchen.domain.gateway.view.OrderLineView;
import com.pizzify.kitchen.domain.gateway.view.OrderView;
import com.pizzify.kitchen.domain.service.OrderLookupService;
import com.pizzify.kitchen.domain.service.TicketUniquenessService;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("OpenKitchenTicketUseCase")
class OpenKitchenTicketUseCaseTest {

    @Mock
    OrderLookupGateway orderLookupGateway;

    @Mock
    KitchenTicketPersistenceGateway persistence;

    OpenKitchenTicketUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new OpenKitchenTicketUseCaseImpl(
            persistence,
            new OrderLookupService(orderLookupGateway),
            new TicketUniquenessService(persistence));
    }

    private OrderView preparingWithOneItem() {
        return new OrderView("PREPARING", List.of(new OrderLineView(UUID.randomUUID(), "Margherita", 2)));
    }

    @Test
    @DisplayName("Opens the ticket QUEUED with the order snapshot")
    void givenPreparingOrder_whenOpening_thenReturnQueued() {
        when(orderLookupGateway.find(any())).thenReturn(Optional.of(preparingWithOneItem()));

        Result<KitchenTicketResponse> result = useCase.execute(new OpenKitchenTicketCommand(UUID.randomUUID()));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().status()).isEqualTo(ProductionStatus.QUEUED.name());
        assertThat(result.value().items()).hasSize(1);
        assertThat(result.value().items().getFirst().productName()).isEqualTo("Margherita");
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("Rejects with order.not_found when the order does not exist")
    void givenMissingOrder_whenOpening_thenReturnOrderNotFound() {
        when(orderLookupGateway.find(any())).thenReturn(Optional.empty());

        Result<KitchenTicketResponse> result = useCase.execute(new OpenKitchenTicketCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("orderId");
        assertThat(result.error().details().get("orderId")).contains("não encontrado");
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects with order.not_preparing when the order is not in preparation")
    void givenOrderNotPreparing_whenOpening_thenReturnNotPreparing() {
        when(orderLookupGateway.find(any()))
            .thenReturn(Optional.of(new OrderView("RECEIVED", List.of(new OrderLineView(UUID.randomUUID(), "X", 1)))));

        Result<KitchenTicketResponse> result = useCase.execute(new OpenKitchenTicketCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details().get("orderId")).contains("preparo");
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects with CONFLICT when a ticket already exists for the order")
    void givenExistingTicket_whenOpening_thenReturnConflict() {
        when(persistence.existsByOrderId(any())).thenReturn(true);

        Result<KitchenTicketResponse> result = useCase.execute(new OpenKitchenTicketCommand(UUID.randomUUID()));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(KitchenErrorCodes.KITCHEN_TICKET_ALREADY_EXISTS.code());
        verify(orderLookupGateway, never()).find(any());
        verify(persistence, never()).save(any());
    }
}
