package com.pizzify.application.inventory.stockitem.update;

import com.pizzify.inventory.application.stockitem.update.UpdateStockItemCommand;
import com.pizzify.inventory.application.stockitem.update.UpdateStockItemUseCaseImpl;
import com.pizzify.inventory.domain.aggregate.StockItem;
import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.enums.InventoryErrorCodes;
import com.pizzify.inventory.domain.enums.UnitOfMeasure;
import com.pizzify.inventory.domain.gateway.StockItemPersistenceGateway;
import com.pizzify.inventory.domain.service.StockItemUniquenessService;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
@DisplayName("UpdateStockItemUseCase")
class UpdateStockItemUseCaseTest {

    @Mock
    StockItemPersistenceGateway persistence;

    UpdateStockItemUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new UpdateStockItemUseCaseImpl(persistence, new StockItemUniquenessService(persistence));
    }

    private UpdateStockItemCommand command(final UUID id, final String name, final UnitOfMeasure unit) {
        return new UpdateStockItemCommand(id, name, unit, new BigDecimal("8.000"));
    }

    @Test
    @DisplayName("Updates the registration data without touching the balance")
    void givenExistingItem_whenUpdating_thenSuccess() {
        StockItemId id = StockItemId.newId();
        StockItem item = aStockItem().withId(id).withName("Farinha").withUnit(UnitOfMeasure.KILOGRAM)
            .withCurrentQuantity(new BigDecimal("10.000")).build();
        when(persistence.findById(id)).thenReturn(Optional.of(item));
        when(persistence.existsByName(any())).thenReturn(false);

        Result<?> result = useCase.execute(command(id.getValue(), "Farinha Especial", UnitOfMeasure.KILOGRAM));

        assertThat(result.isSuccess()).isTrue();
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("Rejects an inexistent item with NOT_FOUND")
    void givenMissingItem_whenUpdating_thenReturnNotFound() {
        when(persistence.findById(any())).thenReturn(Optional.empty());

        Result<?> result = useCase.execute(command(UUID.randomUUID(), "Farinha", UnitOfMeasure.KILOGRAM));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(result.error().code()).isEqualTo(InventoryErrorCodes.INVENTORY_ITEM_NOT_FOUND.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects changing the unit of an item with balance (unit locked)")
    void givenItemWithBalance_whenChangingUnit_thenReturnUnitLocked() {
        StockItemId id = StockItemId.newId();
        StockItem item = aStockItem().withId(id).withUnit(UnitOfMeasure.KILOGRAM)
            .withCurrentQuantity(new BigDecimal("4.000")).build();
        when(persistence.findById(id)).thenReturn(Optional.of(item));

        Result<?> result = useCase.execute(command(id.getValue(), "Farinha", UnitOfMeasure.GRAM));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("unitOfMeasure");
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects a name duplicated by another item with CONFLICT")
    void givenDuplicatedName_whenUpdating_thenReturnConflict() {
        StockItemId id = StockItemId.newId();
        StockItem item = aStockItem().withId(id).withName("Farinha").withUnit(UnitOfMeasure.KILOGRAM)
            .withCurrentQuantity(new BigDecimal("2.000")).build();
        when(persistence.findById(id)).thenReturn(Optional.of(item));
        when(persistence.existsByName("Fermento")).thenReturn(true);

        Result<?> result = useCase.execute(command(id.getValue(), "Fermento", UnitOfMeasure.KILOGRAM));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(InventoryErrorCodes.INVENTORY_ITEM_NAME_DUPLICATE.code());
        verify(persistence, never()).save(any());
    }
}
