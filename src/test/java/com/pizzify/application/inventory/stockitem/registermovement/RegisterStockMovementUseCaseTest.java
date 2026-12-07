package com.pizzify.application.inventory.stockitem.registermovement;

import com.pizzify.inventory.application.stockitem.registermovement.RegisterStockMovementCommand;
import com.pizzify.inventory.application.stockitem.registermovement.RegisterStockMovementUseCaseImpl;
import com.pizzify.inventory.domain.aggregate.StockItem;
import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.enums.InventoryErrorCodes;
import com.pizzify.inventory.domain.enums.MovementType;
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
@DisplayName("RegisterStockMovementUseCase")
class RegisterStockMovementUseCaseTest {

    @Mock
    StockItemPersistenceGateway itemPersistence;

    @Mock
    StockMovementPersistenceGateway movementPersistence;

    @InjectMocks
    RegisterStockMovementUseCaseImpl useCase;

    private RegisterStockMovementCommand command(final UUID itemId, final MovementType type, final String quantity) {
        return new RegisterStockMovementCommand(itemId, type, new BigDecimal(quantity), null);
    }

    @Test
    @DisplayName("ENTRY increases the balance and persists item + movement")
    void givenEntry_whenRegistering_thenBalanceIncreasesAndSaved() {
        StockItemId id = StockItemId.newId();
        StockItem item = aStockItem().withId(id).withCurrentQuantity(new BigDecimal("2.000")).build();
        when(itemPersistence.findById(id)).thenReturn(Optional.of(item));

        Result<?> result = useCase.execute(command(id.getValue(), MovementType.ENTRY, "3.000"));

        assertThat(result.isSuccess()).isTrue();
        assertThat(item.getCurrentQuantity().amount()).isEqualByComparingTo("5.000");
        verify(itemPersistence).save(item);
        verify(movementPersistence).save(any());
    }

    @Test
    @DisplayName("ISSUE decreases the balance")
    void givenIssue_whenRegistering_thenBalanceDecreases() {
        StockItemId id = StockItemId.newId();
        StockItem item = aStockItem().withId(id).withCurrentQuantity(new BigDecimal("5.000")).build();
        when(itemPersistence.findById(id)).thenReturn(Optional.of(item));

        Result<?> result = useCase.execute(command(id.getValue(), MovementType.ISSUE, "2.000"));

        assertThat(result.isSuccess()).isTrue();
        assertThat(item.getCurrentQuantity().amount()).isEqualByComparingTo("3.000");
    }

    @Test
    @DisplayName("ISSUE beyond the balance is rejected and nothing is persisted")
    void givenIssueBeyondBalance_whenRegistering_thenInsufficientAndNoSave() {
        StockItemId id = StockItemId.newId();
        StockItem item = aStockItem().withId(id).withCurrentQuantity(new BigDecimal("1.000")).build();
        when(itemPersistence.findById(id)).thenReturn(Optional.of(item));

        Result<?> result = useCase.execute(command(id.getValue(), MovementType.ISSUE, "2.000"));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("quantity");
        assertThat(item.getCurrentQuantity().amount()).isEqualByComparingTo("1.000");
        verify(itemPersistence, never()).save(any());
        verify(movementPersistence, never()).save(any());
    }

    @Test
    @DisplayName("A non-positive quantity is rejected with the movement code")
    void givenZeroQuantity_whenRegistering_thenQuantityInvalid() {
        StockItemId id = StockItemId.newId();
        StockItem item = aStockItem().withId(id).withCurrentQuantity(new BigDecimal("5.000")).build();
        when(itemPersistence.findById(id)).thenReturn(Optional.of(item));

        Result<?> result = useCase.execute(command(id.getValue(), MovementType.ENTRY, "0"));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("quantity");
        verify(itemPersistence, never()).save(any());
    }

    @Test
    @DisplayName("An inexistent item is rejected with NOT_FOUND")
    void givenMissingItem_whenRegistering_thenNotFound() {
        when(itemPersistence.findById(any())).thenReturn(Optional.empty());

        Result<?> result = useCase.execute(command(UUID.randomUUID(), MovementType.ENTRY, "3.000"));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(result.error().code()).isEqualTo(InventoryErrorCodes.INVENTORY_ITEM_NOT_FOUND.code());
    }

    @Test
    @DisplayName("An inactive item is rejected with inactive")
    void givenInactiveItem_whenRegistering_thenInactive() {
        StockItemId id = StockItemId.newId();
        StockItem item = aStockItem().withId(id).inactive().withCurrentQuantity(new BigDecimal("5.000")).build();
        when(itemPersistence.findById(id)).thenReturn(Optional.of(item));

        Result<?> result = useCase.execute(command(id.getValue(), MovementType.ENTRY, "3.000"));

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("status");
        verify(itemPersistence, never()).save(any());
    }
}
