package com.pizzify.application.inventory.movement.list;

import com.pizzify.inventory.application.common.StockMovementResponse;
import com.pizzify.inventory.application.movement.list.ListMovementsQuery;
import com.pizzify.inventory.application.movement.list.ListMovementsUseCaseImpl;
import com.pizzify.inventory.domain.aggregate.StockItem;
import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.aggregate.StockMovement;
import com.pizzify.inventory.domain.enums.InventoryErrorCodes;
import com.pizzify.inventory.domain.enums.MovementType;
import com.pizzify.inventory.domain.gateway.StockItemPersistenceGateway;
import com.pizzify.inventory.domain.gateway.StockMovementQueryGateway;
import com.pizzify.inventory.domain.valueobject.Quantity;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.pizzify.inventory.support.StockItemTestDataBuilder.aStockItem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ListMovementsUseCase")
class ListMovementsUseCaseTest {

    @Mock
    StockItemPersistenceGateway stockItemPersistence;

    @Mock
    StockMovementQueryGateway movementQuery;

    @InjectMocks
    ListMovementsUseCaseImpl useCase;

    @Test
    @DisplayName("Filters by type and period, paginating the ledger of an existing item")
    void givenExistingItem_whenListingFiltered_thenPaged() {
        final StockItemId itemId = StockItemId.newId();
        final StockItem item = aStockItem().withId(itemId).build();
        final Instant from = Instant.parse("2026-12-01T00:00:00Z");
        final Instant to = Instant.parse("2026-12-07T23:59:59Z");
        when(stockItemPersistence.findById(itemId)).thenReturn(Optional.of(item));
        when(movementQuery.findByItem(eq(itemId), eq(MovementType.ISSUE), eq(from), eq(to), eq(0), eq(20)))
            .thenReturn(List.of(
                StockMovement.issue(itemId, Quantity.of(new BigDecimal("4.000")), "consumo")));
        when(movementQuery.count(itemId, MovementType.ISSUE, from, to)).thenReturn(1L);

        final Result<PageResult<StockMovementResponse>> result =
            useCase.execute(new ListMovementsQuery(itemId.getValue(), MovementType.ISSUE, from, to, 0, 20));

        assertThat(result.isSuccess()).isTrue();
        final PageResult<StockMovementResponse> page = result.value();
        assertThat(page.content()).hasSize(1);
        assertThat(page.content().getFirst().type()).isEqualTo("ISSUE");
        assertThat(page.totalElements()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Returns an empty page when nothing matches the filter")
    void givenNoMatch_whenListing_thenEmptyPage() {
        final StockItemId itemId = StockItemId.newId();
        when(stockItemPersistence.findById(itemId)).thenReturn(Optional.of(aStockItem().withId(itemId).build()));
        when(movementQuery.findByItem(eq(itemId), any(), any(), any(), eq(0), eq(20))).thenReturn(List.of());
        when(movementQuery.count(eq(itemId), any(), any(), any())).thenReturn(0L);

        final Result<PageResult<StockMovementResponse>> result =
            useCase.execute(new ListMovementsQuery(itemId.getValue(), null, null, null, 0, 20));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().content()).isEmpty();
        assertThat(result.value().totalElements()).isZero();
    }

    @Test
    @DisplayName("Fails with item.not_found when the item does not exist")
    void givenMissingItem_whenListing_thenItemNotFound() {
        final UUID itemId = UUID.randomUUID();
        when(stockItemPersistence.findById(StockItemId.of(itemId))).thenReturn(Optional.empty());

        final Result<PageResult<StockMovementResponse>> result =
            useCase.execute(new ListMovementsQuery(itemId, null, null, null, 0, 20));

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(result.error().code()).isEqualTo(InventoryErrorCodes.INVENTORY_ITEM_NOT_FOUND.code());
    }
}
