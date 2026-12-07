package com.pizzify.application.delivery.courier;

import com.pizzify.delivery.application.common.CourierResponse;
import com.pizzify.delivery.application.courier.deactivate.DeactivateCourierCommand;
import com.pizzify.delivery.application.courier.deactivate.DeactivateCourierUseCaseImpl;
import com.pizzify.delivery.application.courier.get.GetCourierByIdQuery;
import com.pizzify.delivery.application.courier.get.GetCourierByIdUseCaseImpl;
import com.pizzify.delivery.application.courier.list.ListCouriersQuery;
import com.pizzify.delivery.application.courier.list.ListCouriersUseCaseImpl;
import com.pizzify.delivery.application.courier.register.RegisterCourierCommand;
import com.pizzify.delivery.application.courier.register.RegisterCourierUseCaseImpl;
import com.pizzify.delivery.domain.gateway.CourierPersistenceGateway;
import com.pizzify.delivery.domain.gateway.CourierQueryGateway;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.pizzify.delivery.support.CourierTestDataBuilder.anActiveCourier;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Courier use cases")
class CourierUseCasesTest {

    @Mock
    CourierPersistenceGateway persistence;

    @Mock
    CourierQueryGateway query;

    @Nested
    @DisplayName("RegisterCourier")
    class Register {

        @Test
        @DisplayName("Registers an active courier")
        void givenValidData_whenRegistering_thenActive() {
            RegisterCourierUseCaseImpl useCase = new RegisterCourierUseCaseImpl(persistence);

            Result<CourierResponse> result = useCase.execute(new RegisterCourierCommand("João", "11988887777"));

            assertThat(result.isSuccess()).isTrue();
            assertThat(result.value().active()).isTrue();
            assertThat(result.value().name()).isEqualTo("João");
            verify(persistence).save(any());
        }

        @Test
        @DisplayName("Rejects invalid data accumulating validation errors")
        void givenInvalidData_whenRegistering_thenValidation() {
            RegisterCourierUseCaseImpl useCase = new RegisterCourierUseCaseImpl(persistence);

            Result<CourierResponse> result = useCase.execute(new RegisterCourierCommand("", "123"));

            assertThat(result.isFailure()).isTrue();
            assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
            assertThat(result.error().details()).containsKeys("name", "phone");
            verify(persistence, never()).save(any());
        }
    }

    @Nested
    @DisplayName("DeactivateCourier")
    class Deactivate {

        @Test
        @DisplayName("Deactivates an existing courier")
        void givenExisting_whenDeactivating_thenInactive() {
            DeactivateCourierUseCaseImpl useCase = new DeactivateCourierUseCaseImpl(persistence);
            when(persistence.findById(any())).thenReturn(Optional.of(anActiveCourier().build()));

            Result<CourierResponse> result = useCase.execute(new DeactivateCourierCommand(UUID.randomUUID()));

            assertThat(result.isSuccess()).isTrue();
            assertThat(result.value().active()).isFalse();

            ArgumentCaptor<com.pizzify.delivery.domain.aggregate.Courier> captor =
                ArgumentCaptor.forClass(com.pizzify.delivery.domain.aggregate.Courier.class);
            verify(persistence).save(captor.capture());
            assertThat(captor.getValue().isActive()).isFalse();
        }

        @Test
        @DisplayName("Returns NOT_FOUND when the courier does not exist")
        void givenMissing_whenDeactivating_thenNotFound() {
            DeactivateCourierUseCaseImpl useCase = new DeactivateCourierUseCaseImpl(persistence);
            when(persistence.findById(any())).thenReturn(Optional.empty());

            Result<CourierResponse> result = useCase.execute(new DeactivateCourierCommand(UUID.randomUUID()));

            assertThat(result.isFailure()).isTrue();
            assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
            verify(persistence, never()).save(any());
        }
    }

    @Nested
    @DisplayName("GetCourierById")
    class GetById {

        @Test
        @DisplayName("Returns the courier when it exists")
        void givenExisting_whenGetting_thenSuccess() {
            GetCourierByIdUseCaseImpl useCase = new GetCourierByIdUseCaseImpl(persistence);
            when(persistence.findById(any())).thenReturn(Optional.of(anActiveCourier().build()));

            Result<CourierResponse> result = useCase.execute(new GetCourierByIdQuery(UUID.randomUUID()));

            assertThat(result.isSuccess()).isTrue();
        }

        @Test
        @DisplayName("Returns NOT_FOUND when it does not exist")
        void givenMissing_whenGetting_thenNotFound() {
            GetCourierByIdUseCaseImpl useCase = new GetCourierByIdUseCaseImpl(persistence);
            when(persistence.findById(any())).thenReturn(Optional.empty());

            Result<CourierResponse> result = useCase.execute(new GetCourierByIdQuery(UUID.randomUUID()));

            assertThat(result.isFailure()).isTrue();
            assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        }
    }

    @Nested
    @DisplayName("ListCouriers")
    class ListCouriers {

        @Test
        @DisplayName("Lists a page of couriers clamping the page size")
        void givenCouriers_whenListing_thenPaged() {
            ListCouriersUseCaseImpl useCase = new ListCouriersUseCaseImpl(query);
            when(query.findAll(eq(0), eq(100))).thenReturn(List.of(anActiveCourier().build()));
            when(query.count()).thenReturn(1L);

            Result<PageResult<CourierResponse>> result = useCase.execute(new ListCouriersQuery(0, 500));

            assertThat(result.isSuccess()).isTrue();
            assertThat(result.value().content()).hasSize(1);
            assertThat(result.value().totalElements()).isEqualTo(1);
        }
    }
}
