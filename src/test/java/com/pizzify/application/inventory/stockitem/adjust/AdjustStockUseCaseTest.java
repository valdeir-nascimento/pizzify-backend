package com.pizzify.application.inventory.stockitem.adjust;

import com.pizzify.inventory.application.stockitem.adjust.AdjustStockCommand;
import com.pizzify.inventory.application.stockitem.adjust.AdjustStockUseCaseImpl;
import com.pizzify.inventory.domain.aggregate.StockItem;
import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.enums.InventoryErrorCodes;
import com.pizzify.inventory.domain.gateway.StockItemPersistenceGateway;
import com.pizzify.inventory.domain.gateway.StockMovementPersistenceGateway;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static com.pizzify.inventory.support.StockItemTestDataBuilder.aStockItem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("AdjustStockUseCase")
class AdjustStockUseCaseTest {

    @Mock
    StockItemPersistenceGateway itemPersistence;

    @Mock
    StockMovementPersistenceGateway movementPersistence;

    @InjectMocks
    AdjustStockUseCaseImpl useCase;

    @Test
    @DisplayName("Adjusts the balance to the counted quantity")
    void givenCountedQuantity_whenAdjusting_thenBalanceIsCounted() {
        StockItemId id = StockItemId.newId();
        StockItem item = aStockItem().withId(id).withCurrentQuantity(new BigDecimal("5.000")).build();
        when(itemPersistence.findById(id)).thenReturn(Optional.of(item));

        Result<?> result = useCase.execute(new AdjustStockCommand(id.getValue(), new BigDecimal("4.500"), "contagem"));

        assertThat(result.isSuccess()).isTrue();
        assertThat(item.getCurrentQuantity().amount()).isEqualByComparingTo("4.500");
        verify(itemPersistence).save(item);
        verify(movementPersistence).save(any());
    }

    @Test
    @DisplayName("Rejects a negative counted quantity")
    void givenNegativeCounted_whenAdjusting_thenQuantityInvalid() {
        StockItemId id = StockItemId.newId();
        StockItem item = aStockItem().withId(id).withCurrentQuantity(new BigDecimal("5.000")).build();
        when(itemPersistence.findById(id)).thenReturn(Optional.of(item));

        Result<?> result = useCase.execute(new AdjustStockCommand(id.getValue(), new BigDecimal("-1"), null));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("quantity");
        verify(itemPersistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects an inexistent item with NOT_FOUND")
    void givenMissingItem_whenAdjusting_thenNotFound() {
        when(itemPersistence.findById(any())).thenReturn(Optional.empty());

        Result<?> result = useCase.execute(new AdjustStockCommand(UUID.randomUUID(), new BigDecimal("4.500"), null));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().code()).isEqualTo(InventoryErrorCodes.INVENTORY_ITEM_NOT_FOUND.code());
    }

    @Test
    @DisplayName("Rejects an inactive item")
    void givenInactiveItem_whenAdjusting_thenInactive() {
        StockItemId id = StockItemId.newId();
        StockItem item = aStockItem().withId(id).inactive().withCurrentQuantity(new BigDecimal("5.000")).build();
        when(itemPersistence.findById(id)).thenReturn(Optional.of(item));

        Result<?> result = useCase.execute(new AdjustStockCommand(id.getValue(), new BigDecimal("4.500"), null));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("status");
        verify(itemPersistence, never()).save(any());
    }
}
