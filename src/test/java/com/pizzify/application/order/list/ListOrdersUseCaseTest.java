package com.pizzify.application.order.list;

import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.order.application.retrieve.list.ListOrdersQuery;
import com.pizzify.order.application.retrieve.list.ListOrdersUseCaseImpl;
import com.pizzify.order.domain.enums.OrderStatus;
import com.pizzify.order.domain.gateway.OrderQueryGateway;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static com.pizzify.order.support.OrderTestDataBuilder.aDeliveryOrder;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ListOrdersUseCase")
class ListOrdersUseCaseTest {

    @Mock
    OrderQueryGateway orderQuery;

    ListOrdersUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new ListOrdersUseCaseImpl(orderQuery);
    }

    @Test
    @DisplayName("Passes the customer and status filters through and returns the page")
    void givenFilters_whenListing_thenForwardFiltersAndReturnPage() {
        UUID customerId = UUID.randomUUID();
        when(orderQuery.findAll(eq(customerId), eq(OrderStatus.RECEIVED), eq(0), eq(20)))
            .thenReturn(List.of(aDeliveryOrder().withCustomerId(customerId).build()));
        when(orderQuery.count(eq(customerId), eq(OrderStatus.RECEIVED))).thenReturn(1L);

        Result<PageResult<OrderResponse>> result =
            useCase.execute(new ListOrdersQuery(0, 20, customerId, OrderStatus.RECEIVED));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().content()).hasSize(1);
        assertThat(result.value().totalElements()).isEqualTo(1L);
        verify(orderQuery).findAll(customerId, OrderStatus.RECEIVED, 0, 20);
    }

    @Test
    @DisplayName("Returns an empty page when nothing matches the filter")
    void givenNoMatch_whenListing_thenReturnEmptyPage() {
        when(orderQuery.findAll(eq(null), eq(null), eq(0), eq(20))).thenReturn(List.of());
        when(orderQuery.count(eq(null), eq(null))).thenReturn(0L);

        Result<PageResult<OrderResponse>> result =
            useCase.execute(new ListOrdersQuery(0, 20, null, null));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().content()).isEmpty();
        assertThat(result.value().totalElements()).isZero();
    }
}
