package com.pizzify.inventory.presentation;

import com.pizzify.inventory.application.common.InventoryRefusals;
import com.pizzify.inventory.application.common.OrderConsumptionResponse;
import com.pizzify.inventory.application.facade.OrderConsumptionFacade;
import com.pizzify.inventory.domain.enums.InventoryErrorCodes;
import com.pizzify.inventory.presentation.consumption.OrderConsumptionController;
import com.pizzify.shared.application.Result;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderConsumptionController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("OrderConsumptionController")
class OrderConsumptionControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    OrderConsumptionFacade inventoryFacade;

    private OrderConsumptionResponse response(final UUID orderId) {
        return new OrderConsumptionResponse(UUID.randomUUID(), orderId, Instant.now(),
            List.of(new OrderConsumptionResponse.Line(
                UUID.randomUUID(), UUID.randomUUID(), new BigDecimal("0.400"), false)));
    }

    private String body(final UUID orderId) {
        return "{\"orderId\":\"%s\"}".formatted(orderId);
    }

    @Test
    @DisplayName("201 when registering the consumption of an order")
    void givenValidBody_whenRegistering_thenReturn201() throws Exception {
        final UUID orderId = UUID.randomUUID();
        when(inventoryFacade.registerOrderConsumption(any())).thenReturn(Result.success(response(orderId)));

        mockMvc.perform(post("/api/v1/order-consumptions")
                .contentType(MediaType.APPLICATION_JSON).content(body(orderId)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.orderId").value(orderId.toString()))
            .andExpect(jsonPath("$.lines.length()").value(1));
    }

    @Test
    @DisplayName("404 when the order does not exist")
    void givenMissingOrder_whenRegistering_thenReturn404() throws Exception {
        when(inventoryFacade.registerOrderConsumption(any())).thenReturn(Result.failure(InventoryRefusals.orderNotFound()));

        mockMvc.perform(post("/api/v1/order-consumptions")
                .contentType(MediaType.APPLICATION_JSON).content(body(UUID.randomUUID())))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value(InventoryErrorCodes.INVENTORY_ORDER_NOT_FOUND.code()));
    }

    @Test
    @DisplayName("409 when the order was already consumed")
    void givenAlreadyConsumed_whenRegistering_thenReturn409() throws Exception {
        when(inventoryFacade.registerOrderConsumption(any()))
            .thenReturn(Result.failure(InventoryRefusals.consumptionAlreadyExists()));

        mockMvc.perform(post("/api/v1/order-consumptions")
                .contentType(MediaType.APPLICATION_JSON).content(body(UUID.randomUUID())))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[0].code")
                .value(InventoryErrorCodes.INVENTORY_CONSUMPTION_ALREADY_EXISTS.code()));
    }

    @Test
    @DisplayName("200 when getting the consumption by order")
    void givenExistingConsumption_whenGetting_thenReturn200() throws Exception {
        final UUID orderId = UUID.randomUUID();
        when(inventoryFacade.getConsumptionByOrder(any())).thenReturn(Result.success(response(orderId)));

        mockMvc.perform(get("/api/v1/order-consumptions/by-order/{orderId}", orderId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.orderId").value(orderId.toString()));
    }

    @Test
    @DisplayName("404 when there is no consumption for the order")
    void givenMissingConsumption_whenGetting_thenReturn404() throws Exception {
        when(inventoryFacade.getConsumptionByOrder(any()))
            .thenReturn(Result.failure(InventoryRefusals.consumptionNotFound()));

        mockMvc.perform(get("/api/v1/order-consumptions/by-order/{orderId}", UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value(InventoryErrorCodes.INVENTORY_CONSUMPTION_NOT_FOUND.code()));
    }
}
