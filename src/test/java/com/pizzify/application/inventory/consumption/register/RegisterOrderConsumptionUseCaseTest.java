package com.pizzify.application.inventory.consumption.register;

import com.pizzify.inventory.application.common.OrderConsumptionResponse;
import com.pizzify.inventory.application.consumption.register.RegisterOrderConsumptionCommand;
import com.pizzify.inventory.application.consumption.register.RegisterOrderConsumptionUseCaseImpl;
import com.pizzify.inventory.domain.aggregate.Recipe;
import com.pizzify.inventory.domain.aggregate.RecipeItem;
import com.pizzify.inventory.domain.aggregate.StockItem;
import com.pizzify.inventory.domain.aggregate.StockItemId;
import com.pizzify.inventory.domain.enums.InventoryErrorCodes;
import com.pizzify.inventory.domain.gateway.OrderConsumptionPersistenceGateway;
import com.pizzify.inventory.domain.gateway.OrderItemsGateway;
import com.pizzify.inventory.domain.gateway.RecipePersistenceGateway;
import com.pizzify.inventory.domain.gateway.StockItemPersistenceGateway;
import com.pizzify.inventory.domain.gateway.StockMovementPersistenceGateway;
import com.pizzify.inventory.domain.gateway.view.OrderItemsView;
import com.pizzify.inventory.domain.gateway.view.OrderLineView;
import com.pizzify.inventory.domain.service.OrderConsumptionService;
import com.pizzify.inventory.domain.valueobject.Quantity;
import com.pizzify.shared.application.ErrorType;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.pizzify.inventory.support.StockItemTestDataBuilder.aStockItem;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("RegisterOrderConsumptionUseCase")
class RegisterOrderConsumptionUseCaseTest {

    @Mock
    OrderItemsGateway orderItems;
    @Mock
    RecipePersistenceGateway recipePersistence;
    @Mock
    StockItemPersistenceGateway stockItemPersistence;
    @Mock
    StockMovementPersistenceGateway movementPersistence;
    @Mock
    OrderConsumptionPersistenceGateway consumptionPersistence;

    RegisterOrderConsumptionUseCaseImpl useCase;

    private final UUID orderId = UUID.randomUUID();
    private final UUID pizza = UUID.randomUUID();
    private final StockItemId flourId = StockItemId.newId();

    @BeforeEach
    void setUp() {
        useCase = new RegisterOrderConsumptionUseCaseImpl(
            orderItems, recipePersistence, stockItemPersistence, movementPersistence, consumptionPersistence,
            new OrderConsumptionService());
    }

    private Recipe pizzaRecipe(final String qtyPerUnit) {
        return Recipe.define(pizza, List.of(RecipeItem.of(flourId, Quantity.of(new BigDecimal(qtyPerUnit)))));
    }

    @Test
    @DisplayName("Fails with order.not_found when the order does not exist")
    void givenMissingOrder_whenRegistering_thenOrderNotFound() {
        when(consumptionPersistence.existsByOrderId(orderId)).thenReturn(false);
        when(orderItems.find(orderId)).thenReturn(Optional.empty());

        final Result<OrderConsumptionResponse> result =
            useCase.execute(new RegisterOrderConsumptionCommand(orderId));

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.error().type()).isEqualTo(ErrorType.NOT_FOUND);
        assertThat(result.error().code()).isEqualTo(InventoryErrorCodes.INVENTORY_ORDER_NOT_FOUND.code());
        verify(consumptionPersistence, never()).save(any());
    }

    @Test
    @DisplayName("Fails with consumption.already_exists when the order was already consumed")
    void givenAlreadyConsumed_whenRegistering_thenConflict() {
        when(consumptionPersistence.existsByOrderId(orderId)).thenReturn(true);

        final Result<OrderConsumptionResponse> result =
            useCase.execute(new RegisterOrderConsumptionCommand(orderId));

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.error().type()).isEqualTo(ErrorType.CONFLICT);
        assertThat(result.error().code()).isEqualTo(InventoryErrorCodes.INVENTORY_CONSUMPTION_ALREADY_EXISTS.code());
        verify(orderItems, never()).find(any());
    }

    @Test
    @DisplayName("Happy path: generates issues, snapshot and persists, without touching the order")
    void givenOrderWithRecipe_whenRegistering_thenConsumedAndPersisted() {
        final StockItem flour = aStockItem().withId(flourId).withCurrentQuantity(new BigDecimal("5.000")).build();
        when(consumptionPersistence.existsByOrderId(orderId)).thenReturn(false);
        when(orderItems.find(orderId)).thenReturn(Optional.of(
            new OrderItemsView(orderId, "CONFIRMED", List.of(new OrderLineView(pizza, 2)))));
        when(recipePersistence.findByProductId(pizza)).thenReturn(Optional.of(pizzaRecipe("0.200")));
        when(stockItemPersistence.findById(flourId)).thenReturn(Optional.of(flour));

        final Result<OrderConsumptionResponse> result =
            useCase.execute(new RegisterOrderConsumptionCommand(orderId));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().orderId()).isEqualTo(orderId);
        assertThat(result.value().lines()).hasSize(1);
        assertThat(result.value().lines().getFirst().quantity()).isEqualByComparingTo("0.400");

        verify(movementPersistence).saveAll(any());
        verify(stockItemPersistence).save(flour);
        verify(consumptionPersistence).save(any());
        // Ortogonalidade: o saldo foi debitado (5.000 − 0.400), nenhuma escrita no order.
        assertThat(flour.getCurrentQuantity()).isEqualTo(Quantity.of(new BigDecimal("4.600")));
    }

    @Test
    @DisplayName("A product without a recipe yields an ignored line and no movement")
    void givenProductWithoutRecipe_whenRegistering_thenIgnoredLine() {
        when(consumptionPersistence.existsByOrderId(orderId)).thenReturn(false);
        when(orderItems.find(orderId)).thenReturn(Optional.of(
            new OrderItemsView(orderId, "CONFIRMED", List.of(new OrderLineView(pizza, 1)))));
        when(recipePersistence.findByProductId(pizza)).thenReturn(Optional.empty());

        final Result<OrderConsumptionResponse> result =
            useCase.execute(new RegisterOrderConsumptionCommand(orderId));

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value().lines()).hasSize(1);
        assertThat(result.value().lines().getFirst().ignored()).isTrue();
    }

    @Test
    @DisplayName("Insufficient balance is consumed in full (negative balance), never refused")
    void givenInsufficientBalance_whenRegistering_thenNegativeAndNotRefused() {
        final StockItem flour = aStockItem().withId(flourId).withCurrentQuantity(new BigDecimal("0.100")).build();
        when(consumptionPersistence.existsByOrderId(orderId)).thenReturn(false);
        when(orderItems.find(orderId)).thenReturn(Optional.of(
            new OrderItemsView(orderId, "CONFIRMED", List.of(new OrderLineView(pizza, 3)))));
        when(recipePersistence.findByProductId(pizza)).thenReturn(Optional.of(pizzaRecipe("0.200")));
        when(stockItemPersistence.findById(flourId)).thenReturn(Optional.of(flour));

        final ArgumentCaptor<StockItem> captor = ArgumentCaptor.forClass(StockItem.class);

        final Result<OrderConsumptionResponse> result =
            useCase.execute(new RegisterOrderConsumptionCommand(orderId));

        assertThat(result.isSuccess()).isTrue();
        verify(stockItemPersistence).save(captor.capture());
        // 3 × 0.200 = 0.600; 0.100 − 0.600 = −0.500 (ruptura aceita, baixa não recusada).
        assertThat(captor.getValue().getCurrentQuantity().isNegative()).isTrue();
    }
}
