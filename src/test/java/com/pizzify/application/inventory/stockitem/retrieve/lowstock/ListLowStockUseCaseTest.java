package com.pizzify.application.inventory.stockitem.retrieve.lowstock;

import com.pizzify.inventory.application.common.LowStockItemResponse;
import com.pizzify.inventory.application.stockitem.retrieve.lowstock.ListLowStockQuery;
import com.pizzify.inventory.application.stockitem.retrieve.lowstock.ListLowStockUseCaseImpl;
import com.pizzify.inventory.domain.gateway.StockItemQueryGateway;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static com.pizzify.inventory.support.StockItemTestDataBuilder.aStockItem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ListLowStockUseCase")
class ListLowStockUseCaseTest {

    @Mock
    StockItemQueryGateway queryGateway;

    @InjectMocks
    ListLowStockUseCaseImpl useCase;

    @Test
    @DisplayName("Maps low-stock items marking rupture and missing-to-minimum")
    void givenBelowMinimum_whenListing_thenMapped() {
        when(queryGateway.findBelowMinimum()).thenReturn(List.of(
            aStockItem().withName("Farinha").withCurrentQuantity(new BigDecimal("2.000"))
                .withMinimumQuantity(new BigDecimal("5.000")).build(),
            aStockItem().withName("Queijo").withCurrentQuantity(new BigDecimal("0.000"))
                .withMinimumQuantity(new BigDecimal("3.000")).build()));

        Result<List<LowStockItemResponse>> result = useCase.execute(new ListLowStockQuery());

        assertThat(result.isSuccess()).isTrue();
        List<LowStockItemResponse> content = result.value();
        assertThat(content).hasSize(2);

        LowStockItemResponse first = content.getFirst();
        assertThat(first.missingToMinimum()).isEqualByComparingTo("3.000");
        assertThat(first.rupture()).isFalse();

        LowStockItemResponse second = content.get(1);
        assertThat(second.rupture()).isTrue();
        assertThat(second.missingToMinimum()).isEqualByComparingTo("3.000");
    }

    @Test
    @DisplayName("Returns an empty list when nothing is below the minimum")
    void givenNoneBelow_whenListing_thenEmpty() {
        when(queryGateway.findBelowMinimum()).thenReturn(List.of());

        Result<List<LowStockItemResponse>> result = useCase.execute(new ListLowStockQuery());

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value()).isEmpty();
    }
}
