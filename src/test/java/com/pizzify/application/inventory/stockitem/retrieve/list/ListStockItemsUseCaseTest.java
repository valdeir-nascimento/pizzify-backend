package com.pizzify.application.inventory.stockitem.retrieve.list;

import com.pizzify.inventory.application.common.StockItemResponse;
import com.pizzify.inventory.application.stockitem.retrieve.list.ListStockItemsQuery;
import com.pizzify.inventory.application.stockitem.retrieve.list.ListStockItemsUseCaseImpl;
import com.pizzify.inventory.domain.enums.StockItemStatus;
import com.pizzify.inventory.domain.gateway.StockItemQueryGateway;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static com.pizzify.inventory.support.StockItemTestDataBuilder.aStockItem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ListStockItemsUseCase")
class ListStockItemsUseCaseTest {

    @Mock
    StockItemQueryGateway queryGateway;

    @InjectMocks
    ListStockItemsUseCaseImpl useCase;

    @Test
    @DisplayName("Lists items honoring the status/name filter and pagination")
    void givenFilter_whenListing_thenReturnPage() {
        when(queryGateway.findAll(eq(StockItemStatus.ACTIVE), eq("far"), eq(0), eq(20)))
            .thenReturn(List.of(aStockItem().withName("Farinha").build()));
        when(queryGateway.count(eq(StockItemStatus.ACTIVE), eq("far"))).thenReturn(1L);

        Result<PageResult<StockItemResponse>> result =
            useCase.execute(new ListStockItemsQuery(0, 20, StockItemStatus.ACTIVE, "far"));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().content()).hasSize(1);
        assertThat(result.value().totalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("Returns an empty page when nothing matches")
    void givenNoMatch_whenListing_thenReturnEmptyPage() {
        when(queryGateway.findAll(isNull(), isNull(), eq(0), eq(20))).thenReturn(List.of());
        when(queryGateway.count(isNull(), isNull())).thenReturn(0L);

        Result<PageResult<StockItemResponse>> result =
            useCase.execute(new ListStockItemsQuery(0, 20, null, null));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().content()).isEmpty();
        assertThat(result.value().totalElements()).isZero();
    }
}
