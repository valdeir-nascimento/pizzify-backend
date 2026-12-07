package com.pizzify.application.inventory.stockitem.create;

import com.pizzify.inventory.application.stockitem.create.CreateStockItemCommand;
import com.pizzify.inventory.application.stockitem.create.CreateStockItemUseCaseImpl;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("CreateStockItemUseCase")
class CreateStockItemUseCaseTest {

    @Mock
    StockItemPersistenceGateway persistence;

    CreateStockItemUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new CreateStockItemUseCaseImpl(persistence, new StockItemUniquenessService(persistence));
    }

    private CreateStockItemCommand validCommand() {
        return new CreateStockItemCommand("Farinha de Trigo", UnitOfMeasure.KILOGRAM, new BigDecimal("5.000"));
    }

    @Test
    @DisplayName("Persists an active item with zero balance when valid")
    void givenValidCommand_whenCreating_thenPersistAndReturnSuccess() {
        when(persistence.existsByName(any())).thenReturn(false);

        Result<?> result = useCase.execute(validCommand());

        assertThat(result.isSuccess()).isTrue();
        verify(persistence).save(any());
    }

    @Test
    @DisplayName("Rejects a duplicated name with CONFLICT")
    void givenDuplicatedName_whenCreating_thenReturnConflictAndDoNotSave() {
        when(persistence.existsByName(any())).thenReturn(true);

        Result<?> result = useCase.execute(validCommand());

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(InventoryErrorCodes.INVENTORY_ITEM_NAME_DUPLICATE.code());
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects a negative minimum with VALIDATION without saving")
    void givenNegativeMinimum_whenCreating_thenReturnValidationAndDoNotSave() {
        CreateStockItemCommand command =
            new CreateStockItemCommand("Farinha", UnitOfMeasure.KILOGRAM, new BigDecimal("-1"));

        Result<?> result = useCase.execute(command);

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("minimumQuantity");
        verify(persistence, never()).save(any());
    }

    @Test
    @DisplayName("Rejects a missing unit with VALIDATION without saving")
    void givenNullUnit_whenCreating_thenReturnValidationAndDoNotSave() {
        CreateStockItemCommand command = new CreateStockItemCommand("Farinha", null, new BigDecimal("5.000"));

        Result<?> result = useCase.execute(command);

        assertThat(result.isFailure()).isTrue();
        assertThat(result.error().type()).isEqualTo(ErrorType.VALIDATION);
        assertThat(result.error().details()).containsKey("unitOfMeasure");
        verify(persistence, never()).save(any());
    }
}
