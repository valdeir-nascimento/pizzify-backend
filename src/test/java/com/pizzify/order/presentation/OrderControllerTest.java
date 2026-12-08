package com.pizzify.order.presentation;

import com.pizzify.order.application.common.OrderRefusals;
import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.order.application.facade.OrderFacade;
import com.pizzify.order.domain.enums.OrderErrorCodes;
import com.pizzify.order.domain.enums.OrderStatus;
import com.pizzify.order.presentation.order.OrderController;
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
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static com.pizzify.order.support.OrderTestDataBuilder.aDeliveryOrder;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("OrderController")
class OrderControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    OrderFacade orderFacade;

    private String placePayload() {
        return """
            {"customerId":"%s","deliveryType":"DELIVERY","addressId":"%s","items":[{"productId":"%s","quantity":2}]}
            """.formatted(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
    }

    private Notification notificationWith(OrderErrorCodes code, String message, String field) {
        Notification notification = Notification.create();
        notification.append(ErrorMessage.of(code, message, field));
        return notification;
    }

    @Test
    @DisplayName("201 when placing an order")
    void givenValidBody_whenPlacing_thenReturn201() throws Exception {
        OrderResponse response = aDeliveryOrder().buildResponse();
        when(orderFacade.place(any())).thenReturn(Result.success(response));

        mockMvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON).content(placePayload()))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("RECEIVED"))
            .andExpect(jsonPath("$.total").value(79.80))
            .andExpect(jsonPath("$.items.length()").value(1));
    }

    @Test
    @DisplayName("422 accumulating multiple validation errors")
    void givenMultipleInvalidFields_whenPlacing_thenReturn422WithAllErrors() throws Exception {
        Notification notification = Notification.create();
        notification.append(ErrorMessage.of(OrderErrorCodes.ORDER_ITEM_QUANTITY_INVALID, "Quantidade inválida.", "items"));
        notification.append(ErrorMessage.of(OrderErrorCodes.ORDER_ADDRESS_REQUIRED, "Endereço obrigatório.", "addressId"));
        when(orderFacade.place(any())).thenReturn(Result.failure(OrderRefusals.from(notification)));

        mockMvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON).content(placePayload()))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors.length()", greaterThanOrEqualTo(2)));
    }

    @Test
    @DisplayName("200 when getting an existing order by id")
    void givenExistingOrder_whenGettingById_thenReturn200() throws Exception {
        when(orderFacade.getById(any())).thenReturn(Result.success(aDeliveryOrder().buildResponse()));

        mockMvc.perform(get("/api/v1/orders/{id}", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("RECEIVED"));
    }

    @Test
    @DisplayName("404 when the order does not exist")
    void givenMissingOrder_whenGettingById_thenReturn404() throws Exception {
        when(orderFacade.getById(any())).thenReturn(Result.failure(OrderRefusals.orderNotFound()));

        mockMvc.perform(get("/api/v1/orders/{id}", UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value(OrderErrorCodes.ORDER_NOT_FOUND.code()));
    }

    @Test
    @DisplayName("200 when listing orders with customer and status filters")
    void givenFilters_whenListing_thenReturn200() throws Exception {
        OrderResponse response = aDeliveryOrder().buildResponse();
        when(orderFacade.list(any())).thenReturn(Result.success(PageResult.of(List.of(response), 0, 20, 1)));

        mockMvc.perform(get("/api/v1/orders")
                .param("customerId", UUID.randomUUID().toString())
                .param("status", "RECEIVED"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(1))
            .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("200 when advancing an order")
    void givenOrder_whenAdvancing_thenReturn200() throws Exception {
        when(orderFacade.advance(any()))
            .thenReturn(Result.success(aDeliveryOrder().withStatus(OrderStatus.PREPARING).buildResponse()));

        mockMvc.perform(post("/api/v1/orders/{id}/advance", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("PREPARING"));
    }

    @Test
    @DisplayName("404 when advancing an inexistent order")
    void givenMissingOrder_whenAdvancing_thenReturn404() throws Exception {
        when(orderFacade.advance(any())).thenReturn(Result.failure(OrderRefusals.orderNotFound()));

        mockMvc.perform(post("/api/v1/orders/{id}/advance", UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value(OrderErrorCodes.ORDER_NOT_FOUND.code()));
    }

    @Test
    @DisplayName("409 when advancing a terminal order")
    void givenTerminalOrder_whenAdvancing_thenReturn409() throws Exception {
        when(orderFacade.advance(any())).thenReturn(Result.failure(
            OrderRefusals.from(notificationWith(OrderErrorCodes.ORDER_TRANSITION_INVALID, "Terminal.", null))));

        mockMvc.perform(post("/api/v1/orders/{id}/advance", UUID.randomUUID()))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[0].code").value(OrderErrorCodes.ORDER_TRANSITION_INVALID.code()));
    }

    @Test
    @DisplayName("200 when cancelling an order")
    void givenOrder_whenCancelling_thenReturn200() throws Exception {
        when(orderFacade.cancel(any()))
            .thenReturn(Result.success(aDeliveryOrder().withStatus(OrderStatus.CANCELLED).buildResponse()));

        mockMvc.perform(post("/api/v1/orders/{id}/cancel", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    @DisplayName("409 when cancelling outside the window")
    void givenDispatchedOrder_whenCancelling_thenReturn409() throws Exception {
        when(orderFacade.cancel(any())).thenReturn(Result.failure(
            OrderRefusals.from(notificationWith(OrderErrorCodes.ORDER_CANCEL_NOT_ALLOWED, "Fora da janela.", null))));

        mockMvc.perform(post("/api/v1/orders/{id}/cancel", UUID.randomUUID()))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[0].code").value(OrderErrorCodes.ORDER_CANCEL_NOT_ALLOWED.code()));
    }
}
