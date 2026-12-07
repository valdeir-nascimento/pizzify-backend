package com.pizzify.inventory.domain;

import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.aggregate.StockMovement;
import com.pizzify.inventory.domain.enums.InventoryErrorCodes;
import com.pizzify.inventory.domain.enums.MovementType;
import com.pizzify.inventory.domain.valueobject.Quantity;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("StockMovement aggregate")
class StockMovementTest {

    private static final StockItemId ITEM = StockItemId.newId();
    private static final Quantity TWO = Quantity.of(new BigDecimal("2.000"));

    @Test
    @DisplayName("entry/issue/loss build a delta movement with its type and no origin")
    void givenValidQuantity_whenBuildingDelta_thenTypedWithoutOrigin() {
        StockMovement entry = StockMovement.entry(ITEM, TWO, "compra");
        StockMovement issue = StockMovement.issue(ITEM, TWO, null);
        StockMovement loss = StockMovement.loss(ITEM, TWO, "quebra");

        assertThat(entry.getType()).isEqualTo(MovementType.ENTRY);
        assertThat(issue.getType()).isEqualTo(MovementType.ISSUE);
        assertThat(loss.getType()).isEqualTo(MovementType.LOSS);
        assertThat(entry.getOrderId()).isNull();
        assertThat(entry.getProductId()).isNull();
        assertThat(entry.getOccurredAt()).isNotNull();
    }

    @Test
    @DisplayName("adjustment accepts a zero quantity")
    void givenZeroQuantity_whenAdjustment_thenCreated() {
        StockMovement adjustment = StockMovement.adjustment(ITEM, Quantity.ZERO, "contagem");

        assertThat(adjustment.getType()).isEqualTo(MovementType.ADJUSTMENT);
        assertThat(adjustment.getQuantity().isZero()).isTrue();
    }

    @Test
    @DisplayName("delta factories reject a non-positive quantity")
    void givenZeroQuantity_whenDelta_thenThrowQuantityInvalid() {
        assertThatThrownBy(() -> StockMovement.entry(ITEM, Quantity.ZERO, null))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(InventoryErrorCodes.INVENTORY_MOVEMENT_QUANTITY_INVALID));
    }

    @Test
    @DisplayName("quantityOf rejects a negative raw value with the movement code")
    void givenNegativeRaw_whenQuantityOf_thenThrowQuantityInvalid() {
        assertThatThrownBy(() -> StockMovement.quantityOf(new BigDecimal("-1")))
            .isInstanceOfSatisfying(DomainException.class, ex -> assertThat(ex.getErrors())
                .extracting(ErrorMessage::code)
                .contains(InventoryErrorCodes.INVENTORY_MOVEMENT_QUANTITY_INVALID));
    }

    @Test
    @DisplayName("issueForOrder stamps the order/product origin")
    void givenOrder_whenIssueForOrder_thenOriginStamped() {
        UUID orderId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        StockMovement movement = StockMovement.issueForOrder(ITEM, TWO, orderId, productId);

        assertThat(movement.getType()).isEqualTo(MovementType.ISSUE);
        assertThat(movement.getOrderId()).isEqualTo(orderId);
        assertThat(movement.getProductId()).isEqualTo(productId);
    }
}
