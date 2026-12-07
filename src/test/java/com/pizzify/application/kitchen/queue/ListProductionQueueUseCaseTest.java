package com.pizzify.application.kitchen.queue;

import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.kitchen.application.retrieve.queue.ListProductionQueueQuery;
import com.pizzify.kitchen.application.retrieve.queue.ListProductionQueueUseCaseImpl;
import com.pizzify.kitchen.domain.enums.ProductionStatus;
import com.pizzify.kitchen.domain.gateway.KitchenTicketQueryGateway;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static com.pizzify.kitchen.support.KitchenTicketTestDataBuilder.aQueuedTicket;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ListProductionQueueUseCase")
class ListProductionQueueUseCaseTest {

    @Mock
    KitchenTicketQueryGateway queryGateway;

    ListProductionQueueUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new ListProductionQueueUseCaseImpl(queryGateway);
    }

    @Test
    @DisplayName("Returns a page filtered by status")
    void givenStatusFilter_whenListing_thenReturnFilteredPage() {
        when(queryGateway.findQueue(eq(ProductionStatus.QUEUED), eq(0), eq(20)))
            .thenReturn(List.of(aQueuedTicket().build()));
        when(queryGateway.count(eq(ProductionStatus.QUEUED))).thenReturn(1L);

        Result<PageResult<KitchenTicketResponse>> result =
            useCase.execute(new ListProductionQueueQuery(0, 20, ProductionStatus.QUEUED));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().content()).hasSize(1);
        assertThat(result.value().totalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("Passes a null status when no filter is given")
    void givenNoFilter_whenListing_thenQueriesWithNullStatus() {
        when(queryGateway.findQueue(isNull(), eq(0), eq(20))).thenReturn(List.of(aQueuedTicket().build()));
        when(queryGateway.count(isNull())).thenReturn(1L);

        Result<PageResult<KitchenTicketResponse>> result =
            useCase.execute(new ListProductionQueueQuery(0, 20, null));

        assertThat(result.isSuccess()).isTrue();
        verify(queryGateway).findQueue(isNull(), eq(0), eq(20));
    }

    @Test
    @DisplayName("Returns an empty page when nothing matches")
    void givenNoMatch_whenListing_thenReturnEmptyPage() {
        when(queryGateway.findQueue(eq(ProductionStatus.READY), eq(0), eq(20))).thenReturn(List.of());
        when(queryGateway.count(eq(ProductionStatus.READY))).thenReturn(0L);

        Result<PageResult<KitchenTicketResponse>> result =
            useCase.execute(new ListProductionQueueQuery(0, 20, ProductionStatus.READY));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().content()).isEmpty();
        assertThat(result.value().totalElements()).isZero();
    }
}
