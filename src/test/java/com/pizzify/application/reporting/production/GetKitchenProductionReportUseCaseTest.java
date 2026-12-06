package com.pizzify.application.reporting.production;

import com.pizzify.reporting.application.common.KitchenProductionReportResponse;
import com.pizzify.reporting.application.production.GetKitchenProductionReportQuery;
import com.pizzify.reporting.application.production.GetKitchenProductionReportUseCaseImpl;
import com.pizzify.reporting.domain.gateway.KitchenProductionGateway;
import com.pizzify.reporting.domain.service.KitchenProductionCalculator;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static com.pizzify.reporting.support.ReportingTestData.aKitchenTicket;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetKitchenProductionReportUseCase")
class GetKitchenProductionReportUseCaseTest {

    private static final Instant FROM = Instant.parse("2026-12-01T00:00:00Z");
    private static final Instant TO = Instant.parse("2026-12-31T23:59:59Z");

    @Mock
    KitchenProductionGateway kitchenProductionGateway;

    GetKitchenProductionReportUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new GetKitchenProductionReportUseCaseImpl(kitchenProductionGateway, new KitchenProductionCalculator());
    }

    @Test
    @DisplayName("Returns the production report for the period")
    void givenValidPeriod_whenExecuting_thenReturnsReport() {
        when(kitchenProductionGateway.findProduction(any())).thenReturn(List.of(
            aKitchenTicket().readyAfter(10).build(),
            aKitchenTicket().readyAfter(20).build(),
            aKitchenTicket().queued().build()));

        final Result<KitchenProductionReportResponse> result =
            useCase.execute(new GetKitchenProductionReportQuery(FROM, TO));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().ready()).isEqualTo(2);
        assertThat(result.value().queued()).isEqualTo(1);
        assertThat(result.value().averageProductionMinutes()).isEqualByComparingTo("15.00");
    }

    @Test
    @DisplayName("Rejects a missing period and reads no source")
    void givenMissingPeriod_whenExecuting_thenValidationFailure() {
        final Result<KitchenProductionReportResponse> result =
            useCase.execute(new GetKitchenProductionReportQuery(null, null));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        verifyNoInteractions(kitchenProductionGateway);
    }
}
