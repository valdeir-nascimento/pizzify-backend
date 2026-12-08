package com.pizzify.inventory.presentation;

import com.pizzify.inventory.application.common.InventoryRefusals;
import com.pizzify.inventory.application.common.LowStockItemResponse;
import com.pizzify.inventory.application.common.StockItemResponse;
import com.pizzify.inventory.application.common.StockMovementResponse;
import com.pizzify.inventory.application.facade.StockItemLifecycleFacade;
import com.pizzify.inventory.application.facade.StockItemQueryFacade;
import com.pizzify.inventory.application.facade.StockItemRegistrationFacade;
import com.pizzify.inventory.application.facade.StockMovementFacade;
import com.pizzify.inventory.domain.enums.InventoryErrorCodes;
import com.pizzify.inventory.presentation.inventory.StockItemController;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.ErrorMessage;
import com.pizzify.shared.domain.validation.handler.Notification;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static com.pizzify.inventory.support.StockItemTestDataBuilder.aStockItem;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(StockItemController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("StockItemController")
class StockItemControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    StockItemRegistrationFacade registrationFacade;

    @MockBean
    StockItemLifecycleFacade lifecycleFacade;

    @MockBean
    StockItemQueryFacade queryFacade;

    @MockBean
    StockMovementFacade stockMovementFacade;

    private String payload() {
        return """
            {"name":"Farinha de Trigo","unitOfMeasure":"KILOGRAM","minimumQuantity":5.000}
            """;
    }

    private Notification notificationWith(InventoryErrorCodes code, String message, String field) {
        Notification notification = Notification.create();
        notification.append(ErrorMessage.of(code, message, field));
        return notification;
    }

    @Test
    @DisplayName("201 when creating a stock item")
    void givenValidBody_whenCreating_thenReturn201() throws Exception {
        StockItemResponse response = aStockItem().withName("Farinha de Trigo").buildResponse();
        when(registrationFacade.create(any())).thenReturn(Result.success(response));

        mockMvc.perform(post("/api/v1/stock-items").contentType(MediaType.APPLICATION_JSON).content(payload()))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value("Farinha de Trigo"))
            .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    @DisplayName("409 when the stock item name is duplicated")
    void givenDuplicatedName_whenCreating_thenReturn409() throws Exception {
        when(registrationFacade.create(any())).thenReturn(Result.failure(InventoryRefusals.from(
            notificationWith(InventoryErrorCodes.INVENTORY_ITEM_NAME_DUPLICATE, "Nome duplicado.", "name"))));

        mockMvc.perform(post("/api/v1/stock-items").contentType(MediaType.APPLICATION_JSON).content(payload()))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[0].code").value(InventoryErrorCodes.INVENTORY_ITEM_NAME_DUPLICATE.code()));
    }

    @Test
    @DisplayName("422 when the minimum quantity is invalid")
    void givenInvalidMinimum_whenCreating_thenReturn422() throws Exception {
        when(registrationFacade.create(any())).thenReturn(Result.failure(InventoryRefusals.from(
            notificationWith(InventoryErrorCodes.INVENTORY_ITEM_MINIMUM_INVALID, "Mínimo inválido.", "minimumQuantity"))));

        mockMvc.perform(post("/api/v1/stock-items").contentType(MediaType.APPLICATION_JSON).content(payload()))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[0].field").value("minimumQuantity"));
    }

    @Test
    @DisplayName("200 when getting an existing item by id")
    void givenExistingItem_whenGettingById_thenReturn200() throws Exception {
        StockItemResponse response = aStockItem().withName("Farinha").buildResponse();
        when(queryFacade.getById(any())).thenReturn(Result.success(response));

        mockMvc.perform(get("/api/v1/stock-items/{id}", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Farinha"));
    }

    @Test
    @DisplayName("404 when the item does not exist")
    void givenMissingItem_whenGettingById_thenReturn404() throws Exception {
        when(queryFacade.getById(any())).thenReturn(Result.failure(InventoryRefusals.itemNotFound()));

        mockMvc.perform(get("/api/v1/stock-items/{id}", UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value(InventoryErrorCodes.INVENTORY_ITEM_NOT_FOUND.code()));
    }

    @Test
    @DisplayName("200 when listing items with status/name filters")
    void givenFilters_whenListing_thenReturn200() throws Exception {
        StockItemResponse response = aStockItem().withName("Farinha").buildResponse();
        when(queryFacade.list(any()))
            .thenReturn(Result.success(PageResult.of(List.of(response), 0, 20, 1)));

        mockMvc.perform(get("/api/v1/stock-items").param("status", "ACTIVE").param("name", "far"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(1))
            .andExpect(jsonPath("$.content[0].name").value("Farinha"))
            .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("200 when updating an item")
    void givenValidBody_whenUpdating_thenReturn200() throws Exception {
        StockItemResponse response = aStockItem().withName("Farinha Especial").buildResponse();
        when(registrationFacade.update(any())).thenReturn(Result.success(response));

        mockMvc.perform(put("/api/v1/stock-items/{id}", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON).content(payload()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Farinha Especial"));
    }

    @Test
    @DisplayName("404 when updating an inexistent item")
    void givenMissingItem_whenUpdating_thenReturn404() throws Exception {
        when(registrationFacade.update(any())).thenReturn(Result.failure(InventoryRefusals.itemNotFound()));

        mockMvc.perform(put("/api/v1/stock-items/{id}", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON).content(payload()))
            .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("422 when updating with the unit locked by balance")
    void givenUnitLocked_whenUpdating_thenReturn422() throws Exception {
        when(registrationFacade.update(any())).thenReturn(Result.failure(InventoryRefusals.from(
            notificationWith(InventoryErrorCodes.INVENTORY_ITEM_UNIT_LOCKED, "Unidade travada.", "unitOfMeasure"))));

        mockMvc.perform(put("/api/v1/stock-items/{id}", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON).content(payload()))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[0].field").value("unitOfMeasure"));
    }

    @Test
    @DisplayName("409 when updating to a duplicated name")
    void givenDuplicatedName_whenUpdating_thenReturn409() throws Exception {
        when(registrationFacade.update(any())).thenReturn(Result.failure(InventoryRefusals.from(
            notificationWith(InventoryErrorCodes.INVENTORY_ITEM_NAME_DUPLICATE, "Nome duplicado.", "name"))));

        mockMvc.perform(put("/api/v1/stock-items/{id}", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON).content(payload()))
            .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("200 when activating an item")
    void givenItem_whenActivating_thenReturn200() throws Exception {
        StockItemResponse response = aStockItem().active().buildResponse();
        when(lifecycleFacade.activate(any())).thenReturn(Result.success(response));

        mockMvc.perform(post("/api/v1/stock-items/{id}/activate", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    @DisplayName("200 when deactivating an item")
    void givenItem_whenDeactivating_thenReturn200() throws Exception {
        StockItemResponse response = aStockItem().inactive().buildResponse();
        when(lifecycleFacade.deactivate(any())).thenReturn(Result.success(response));

        mockMvc.perform(post("/api/v1/stock-items/{id}/deactivate", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("INACTIVE"));
    }

    @Test
    @DisplayName("404 when deactivating an inexistent item")
    void givenMissingItem_whenDeactivating_thenReturn404() throws Exception {
        when(lifecycleFacade.deactivate(any())).thenReturn(Result.failure(InventoryRefusals.itemNotFound()));

        mockMvc.perform(post("/api/v1/stock-items/{id}/deactivate", UUID.randomUUID()))
            .andExpect(status().isNotFound());
    }

    private StockMovementResponse movementResponse(String type) {
        return new StockMovementResponse(
            UUID.randomUUID(), UUID.randomUUID(), type, new BigDecimal("3.000"), null, null, null, Instant.now());
    }

    @Test
    @DisplayName("201 when registering a movement")
    void givenValidBody_whenRegisteringMovement_thenReturn201() throws Exception {
        when(stockMovementFacade.registerMovement(any())).thenReturn(Result.success(movementResponse("ENTRY")));

        mockMvc.perform(post("/api/v1/stock-items/{id}/movements", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"type":"ENTRY","quantity":3.000,"reason":"compra"}
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.type").value("ENTRY"));
    }

    @Test
    @DisplayName("404 when registering a movement on an inexistent item")
    void givenMissingItem_whenRegisteringMovement_thenReturn404() throws Exception {
        when(stockMovementFacade.registerMovement(any())).thenReturn(Result.failure(InventoryRefusals.itemNotFound()));

        mockMvc.perform(post("/api/v1/stock-items/{id}/movements", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"type":"ISSUE","quantity":3.000}
                    """))
            .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("422 when the issue exceeds the balance")
    void givenInsufficientBalance_whenRegisteringMovement_thenReturn422() throws Exception {
        when(stockMovementFacade.registerMovement(any())).thenReturn(Result.failure(InventoryRefusals.from(
            notificationWith(InventoryErrorCodes.INVENTORY_STOCK_INSUFFICIENT, "Saldo insuficiente.", "quantity"))));

        mockMvc.perform(post("/api/v1/stock-items/{id}/movements", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"type":"ISSUE","quantity":99.000}
                    """))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[0].field").value("quantity"));
    }

    @Test
    @DisplayName("409 when the balance changes concurrently")
    void givenConcurrentChange_whenRegisteringMovement_thenReturn409() throws Exception {
        when(stockMovementFacade.registerMovement(any()))
            .thenThrow(new ObjectOptimisticLockingFailureException("stock_item", UUID.randomUUID()));

        mockMvc.perform(post("/api/v1/stock-items/{id}/movements", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"type":"ENTRY","quantity":3.000}
                    """))
            .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("201 when adjusting the stock")
    void givenValidBody_whenAdjusting_thenReturn201() throws Exception {
        when(stockMovementFacade.adjust(any())).thenReturn(Result.success(movementResponse("ADJUSTMENT")));

        mockMvc.perform(post("/api/v1/stock-items/{id}/adjust", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"countedQuantity":4.500,"reason":"contagem"}
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.type").value("ADJUSTMENT"));
    }

    @Test
    @DisplayName("422 when the counted quantity is invalid")
    void givenInvalidCounted_whenAdjusting_thenReturn422() throws Exception {
        when(stockMovementFacade.adjust(any())).thenReturn(Result.failure(InventoryRefusals.from(
            notificationWith(InventoryErrorCodes.INVENTORY_MOVEMENT_QUANTITY_INVALID, "Quantidade inválida.", "countedQuantity"))));

        mockMvc.perform(post("/api/v1/stock-items/{id}/adjust", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"countedQuantity":-1}
                    """))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("200 listing the low-stock items")
    void givenLowStock_whenListing_thenReturn200() throws Exception {
        LowStockItemResponse low = new LowStockItemResponse(
            UUID.randomUUID(), "Farinha", "KILOGRAM",
            new BigDecimal("2.000"), new BigDecimal("5.000"), new BigDecimal("3.000"), false, "ACTIVE");
        when(queryFacade.listLowStock(any())).thenReturn(Result.success(List.of(low)));

        mockMvc.perform(get("/api/v1/stock-items/low-stock"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].name").value("Farinha"))
            .andExpect(jsonPath("$[0].missingToMinimum").value(3.000));
    }

    @Test
    @DisplayName("200 with an empty list when nothing is below the minimum")
    void givenNoLowStock_whenListing_thenReturn200Empty() throws Exception {
        when(queryFacade.listLowStock(any())).thenReturn(Result.success(List.of()));

        mockMvc.perform(get("/api/v1/stock-items/low-stock"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("200 when listing the movement history with type/period filters")
    void givenFilters_whenListingMovements_thenReturn200() throws Exception {
        when(stockMovementFacade.listMovements(any()))
            .thenReturn(Result.success(PageResult.of(List.of(movementResponse("ISSUE")), 0, 20, 1)));

        mockMvc.perform(get("/api/v1/stock-items/{id}/movements", UUID.randomUUID())
                .param("type", "ISSUE")
                .param("from", "2026-12-01T00:00:00Z")
                .param("to", "2026-12-07T23:59:59Z"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(1))
            .andExpect(jsonPath("$.content[0].type").value("ISSUE"))
            .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("404 when listing movements of an inexistent item")
    void givenMissingItem_whenListingMovements_thenReturn404() throws Exception {
        when(stockMovementFacade.listMovements(any())).thenReturn(Result.failure(InventoryRefusals.itemNotFound()));

        mockMvc.perform(get("/api/v1/stock-items/{id}/movements", UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value(InventoryErrorCodes.INVENTORY_ITEM_NOT_FOUND.code()));
    }
}
