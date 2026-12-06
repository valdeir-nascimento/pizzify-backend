package com.pizzify.application.delivery.retrieve;

import com.pizzify.delivery.application.common.DeliveryResponse;
import com.pizzify.delivery.application.retrieve.get.GetDeliveryByIdQuery;
import com.pizzify.delivery.application.retrieve.get.GetDeliveryByIdUseCaseImpl;
import com.pizzify.delivery.application.retrieve.getbyorder.GetDeliveryByOrderQuery;
import com.pizzify.delivery.application.retrieve.getbyorder.GetDeliveryByOrderUseCaseImpl;
import com.pizzify.delivery.application.retrieve.list.ListDeliveriesQuery;
import com.pizzify.delivery.application.retrieve.list.ListDeliveriesUseCaseImpl;
import com.pizzify.delivery.domain.enums.DeliveryStatus;
import com.pizzify.delivery.domain.gateway.DeliveryPersistenceGateway;
import com.pizzify.delivery.domain.gateway.DeliveryQueryGateway;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.pizzify.delivery.support.DeliveryTestDataBuilder.anEnRouteDelivery;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Delivery read use cases")
class RetrieveDeliveryUseCasesTest {

    @Mock
    DeliveryPersistenceGateway persistence;

    @Mock
    DeliveryQueryGateway query;

    @Nested
    @DisplayName("GetDeliveryById")
    class GetById {

        @Test
        @DisplayName("Returns the delivery when it exists")
        void givenExisting_whenGettingById_thenSuccess() {
            GetDeliveryByIdUseCaseImpl useCase = new GetDeliveryByIdUseCaseImpl(persistence);
            when(persistence.findById(any())).thenReturn(Optional.of(anEnRouteDelivery().build()));

            Result<DeliveryResponse> result = useCase.execute(new GetDeliveryByIdQuery(UUID.randomUUID()));

            assertThat(result.isSuccess()).isTrue();
            assertThat(result.value().status()).isEqualTo(DeliveryStatus.EN_ROUTE.name());
        }

        @Test
        @DisplayName("Returns NOT_FOUND when it does not exist")
        void givenMissing_whenGettingById_thenNotFound() {
            GetDeliveryByIdUseCaseImpl useCase = new GetDeliveryByIdUseCaseImpl(persistence);
            when(persistence.findById(any())).thenReturn(Optional.empty());

            Result<DeliveryResponse> result = useCase.execute(new GetDeliveryByIdQuery(UUID.randomUUID()));

            assertThat(result.isFailure()).isTrue();
            assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        }
    }

    @Nested
    @DisplayName("GetDeliveryByOrder")
    class GetByOrder {

        @Test
        @DisplayName("Returns the delivery of a given order")
        void givenExisting_whenGettingByOrder_thenSuccess() {
            GetDeliveryByOrderUseCaseImpl useCase = new GetDeliveryByOrderUseCaseImpl(persistence);
            UUID orderId = UUID.randomUUID();
            when(persistence.findByOrderId(orderId)).thenReturn(Optional.of(anEnRouteDelivery().withOrderId(orderId).build()));

            Result<DeliveryResponse> result = useCase.execute(new GetDeliveryByOrderQuery(orderId));

            assertThat(result.isSuccess()).isTrue();
            assertThat(result.value().orderId()).isEqualTo(orderId);
        }

        @Test
        @DisplayName("Returns NOT_FOUND when the order has no delivery")
        void givenMissing_whenGettingByOrder_thenNotFound() {
            GetDeliveryByOrderUseCaseImpl useCase = new GetDeliveryByOrderUseCaseImpl(persistence);
            when(persistence.findByOrderId(any())).thenReturn(Optional.empty());

            Result<DeliveryResponse> result = useCase.execute(new GetDeliveryByOrderQuery(UUID.randomUUID()));

            assertThat(result.isFailure()).isTrue();
            assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        }
    }

    @Nested
    @DisplayName("ListDeliveries")
    class ListDeliveries {

        @Test
        @DisplayName("Lists a page applying the filters and clamping the page size")
        void givenFilters_whenListing_thenPaged() {
            ListDeliveriesUseCaseImpl useCase = new ListDeliveriesUseCaseImpl(query);
            UUID courierId = UUID.randomUUID();
            when(query.findAll(eq(DeliveryStatus.EN_ROUTE), eq(courierId), eq(0), eq(100)))
                .thenReturn(List.of(anEnRouteDelivery().build()));
            when(query.count(DeliveryStatus.EN_ROUTE, courierId)).thenReturn(1L);

            Result<PageResult<DeliveryResponse>> result = useCase.execute(
                new ListDeliveriesQuery(-1, 500, DeliveryStatus.EN_ROUTE, courierId));

            assertThat(result.isSuccess()).isTrue();
            assertThat(result.value().content()).hasSize(1);
            assertThat(result.value().totalElements()).isEqualTo(1);
        }

        @Test
        @DisplayName("Returns an empty page when nothing matches")
        void givenNoMatch_whenListing_thenEmptyPage() {
            ListDeliveriesUseCaseImpl useCase = new ListDeliveriesUseCaseImpl(query);
            when(query.findAll(any(), any(), eq(0), eq(20))).thenReturn(List.of());
            when(query.count(any(), any())).thenReturn(0L);

            Result<PageResult<DeliveryResponse>> result = useCase.execute(
                new ListDeliveriesQuery(0, 20, null, null));

            assertThat(result.isSuccess()).isTrue();
            assertThat(result.value().content()).isEmpty();
            assertThat(result.value().totalElements()).isZero();
        }
    }
}
