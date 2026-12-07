package com.pizzify.inventory.domain;

import com.pizzify.inventory.domain.aggregate.StockItem;
import com.pizzify.inventory.domain.enums.InventoryErrorCodes;
import com.pizzify.inventory.domain.enums.StockItemStatus;
import com.pizzify.inventory.domain.enums.UnitOfMeasure;
import com.pizzify.inventory.domain.valueobject.Quantity;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static com.pizzify.inventory.support.StockItemTestDataBuilder.aStockItem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("StockItem aggregate")
class StockItemTest {

    private static final BigDecimal MINIMUM = new BigDecimal("5.000");

    private StockItem validItem() {
        return StockItem.create("Farinha de Trigo", UnitOfMeasure.KILOGRAM, MINIMUM);
    }

    @Test
    @DisplayName("Creates an active item with zero balance and timestamps")
    void givenValidData_whenCreating_thenActiveWithZeroBalance() {
        StockItem item = validItem();

        assertThat(item.getStatus()).isEqualTo(StockItemStatus.ACTIVE);
        assertThat(item.getCurrentQuantity()).isEqualTo(Quantity.ZERO);
        assertThat(item.getCreatedAt()).isNotNull();
        assertThat(item.getName()).isEqualTo("Farinha de Trigo");
    }

    @Test
    @DisplayName("Rejects a blank name")
    void givenBlankName_whenCreating_thenThrowNameRequired() {
        assertThatThrownBy(() -> StockItem.create("  ", UnitOfMeasure.KILOGRAM, MINIMUM))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(InventoryErrorCodes.INVENTORY_ITEM_NAME_REQUIRED));
    }

    @Test
    @DisplayName("Rejects a missing unit of measure")
    void givenNullUnit_whenCreating_thenThrowUnitRequired() {
        assertThatThrownBy(() -> StockItem.create("Farinha", null, MINIMUM))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(InventoryErrorCodes.INVENTORY_ITEM_UNIT_REQUIRED));
    }

    @Test
    @DisplayName("Rejects a negative minimum quantity")
    void givenNegativeMinimum_whenCreating_thenThrowMinimumInvalid() {
        assertThatThrownBy(() -> StockItem.create("Farinha", UnitOfMeasure.KILOGRAM, new BigDecimal("-1")))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(InventoryErrorCodes.INVENTORY_ITEM_MINIMUM_INVALID));
    }

    @Test
    @DisplayName("Updates registration data without touching the balance")
    void givenItemWithBalance_whenUpdatingKeepingUnit_thenBalanceUnchanged() {
        StockItem item = aStockItem().withUnit(UnitOfMeasure.KILOGRAM).withCurrentQuantity(new BigDecimal("12.000")).build();

        item.updateDetails("Farinha Especial", UnitOfMeasure.KILOGRAM, new BigDecimal("8.000"));

        assertThat(item.getName()).isEqualTo("Farinha Especial");
        assertThat(item.getCurrentQuantity().amount()).isEqualByComparingTo("12.000");
        assertThat(item.getMinimumQuantity().amount()).isEqualByComparingTo("8.000");
    }

    @Test
    @DisplayName("Rejects changing the unit when there is balance")
    void givenItemWithBalance_whenChangingUnit_thenThrowUnitLocked() {
        StockItem item = aStockItem().withUnit(UnitOfMeasure.KILOGRAM).withCurrentQuantity(new BigDecimal("3.000")).build();

        assertThatThrownBy(() -> item.updateDetails("Farinha", UnitOfMeasure.GRAM, MINIMUM))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(InventoryErrorCodes.INVENTORY_ITEM_UNIT_LOCKED));
    }

    @Test
    @DisplayName("Allows changing the unit while there is no balance")
    void givenItemWithoutBalance_whenChangingUnit_thenUnitChanged() {
        StockItem item = aStockItem().withUnit(UnitOfMeasure.KILOGRAM).withCurrentQuantity(BigDecimal.ZERO).build();

        item.updateDetails("Farinha", UnitOfMeasure.GRAM, MINIMUM);

        assertThat(item.getUnitOfMeasure()).isEqualTo(UnitOfMeasure.GRAM);
    }

    @Test
    @DisplayName("activate/deactivate toggles the status")
    void givenItem_whenTogglingStatus_thenStatusChanges() {
        StockItem item = aStockItem().active().build();

        item.deactivate();
        assertThat(item.getStatus()).isEqualTo(StockItemStatus.INACTIVE);

        item.activate();
        assertThat(item.getStatus()).isEqualTo(StockItemStatus.ACTIVE);
    }

    @Test
    @DisplayName("receive adds to the balance")
    void givenItem_whenReceiving_thenBalanceIncreases() {
        StockItem item = aStockItem().withCurrentQuantity(new BigDecimal("2.000")).build();

        item.receive(Quantity.of(new BigDecimal("3.000")));

        assertThat(item.getCurrentQuantity().amount()).isEqualByComparingTo("5.000");
    }

    @Test
    @DisplayName("issue rejects a quantity greater than the balance")
    void givenInsufficientBalance_whenIssuing_thenThrowInsufficient() {
        StockItem item = aStockItem().withCurrentQuantity(new BigDecimal("1.000")).build();

        assertThatThrownBy(() -> item.issue(Quantity.of(new BigDecimal("2.000"))))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(InventoryErrorCodes.INVENTORY_STOCK_INSUFFICIENT));
        assertThat(item.getCurrentQuantity().amount()).isEqualByComparingTo("1.000");
    }

    @Test
    @DisplayName("issue debits the balance when sufficient")
    void givenSufficientBalance_whenIssuing_thenBalanceDecreases() {
        StockItem item = aStockItem().withCurrentQuantity(new BigDecimal("5.000")).build();

        item.issue(Quantity.of(new BigDecimal("2.000")));

        assertThat(item.getCurrentQuantity().amount()).isEqualByComparingTo("3.000");
    }

    @Test
    @DisplayName("issue rejects a movement when the item is inactive")
    void givenInactiveItem_whenIssuing_thenThrowInactive() {
        StockItem item = aStockItem().inactive().withCurrentQuantity(new BigDecimal("5.000")).build();

        assertThatThrownBy(() -> item.issue(Quantity.of(new BigDecimal("1.000"))))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(InventoryErrorCodes.INVENTORY_ITEM_INACTIVE));
    }

    @Test
    @DisplayName("consumeForProduction debits allowing a negative balance (rupture)")
    void givenInsufficientBalance_whenConsumingForProduction_thenBalanceGoesNegative() {
        StockItem item = aStockItem().withCurrentQuantity(new BigDecimal("1.000")).build();

        item.consumeForProduction(Quantity.of(new BigDecimal("3.000")));

        assertThat(item.getCurrentQuantity().isNegative()).isTrue();
        assertThat(item.getCurrentQuantity().amount()).isEqualByComparingTo("-2.000");
    }

    @Test
    @DisplayName("adjustTo sets the balance to the counted quantity")
    void givenItem_whenAdjusting_thenBalanceIsCounted() {
        StockItem item = aStockItem().withCurrentQuantity(new BigDecimal("5.000")).build();

        item.adjustTo(Quantity.of(new BigDecimal("4.500")));

        assertThat(item.getCurrentQuantity().amount()).isEqualByComparingTo("4.500");
    }

    @Test
    @DisplayName("isBelowMinimum is true when the balance is under the minimum")
    void givenBalanceUnderMinimum_whenChecking_thenBelowMinimumIsTrue() {
        StockItem item = aStockItem()
            .withCurrentQuantity(new BigDecimal("2.000"))
            .withMinimumQuantity(new BigDecimal("5.000"))
            .build();

        assertThat(item.isBelowMinimum()).isTrue();
    }
}
