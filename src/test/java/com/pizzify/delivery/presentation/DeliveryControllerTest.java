package com.pizzify.delivery.presentation;

import com.pizzify.delivery.application.common.DeliveryRefusals;
import com.pizzify.delivery.application.common.DeliveryResponse;
import com.pizzify.delivery.application.facade.DeliveryFacade;
import com.pizzify.delivery.domain.enums.DeliveryErrorCodes;
import com.pizzify.delivery.presentation.delivery.DeliveryController;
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

import static com.pizzify.delivery.support.DeliveryTestDataBuilder.aFailedDelivery;
import static com.pizzify.delivery.support.DeliveryTestDataBuilder.anAwaitingDispatchDelivery;
import static com.pizzify.delivery.support.DeliveryTestDataBuilder.aDeliveredDelivery;
import static com.pizzify.delivery.support.DeliveryTestDataBuilder.anEnRouteDelivery;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DeliveryController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("DeliveryController")
class DeliveryControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    DeliveryFacade deliveryFacade;

    private Notification notificationWith(DeliveryErrorCodes code, String message, String field) {
        Notification notification = Notification.create();
        notification.append(ErrorMessage.of(code, message, field));
        return notification;
    }

    @Test
    @DisplayName("201 when registering a delivery")
    void givenValidBody_whenRegistering_thenReturn201() throws Exception {
        when(deliveryFacade.register(any())).thenReturn(Result.success(anAwaitingDispatchDelivery().buildResponse()));

        mockMvc.perform(post("/api/v1/deliveries")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":\"%s\"}".formatted(UUID.randomUUID())))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("AWAITING_DISPATCH"))
            .andExpect(jsonPath("$.address.street").exists())
            .andExpect(jsonPath("$.contact.name").exists());
    }

    @Test
    @DisplayName("409 when a delivery already exists for the order")
    void givenExistingDelivery_whenRegistering_thenReturn409() throws Exception {
        when(deliveryFacade.register(any())).thenReturn(Result.failure(
            DeliveryRefusals.from(notificationWith(DeliveryErrorCodes.DELIVERY_ALREADY_EXISTS, "Já existe entrega.", "orderId"))));

        mockMvc.perform(post("/api/v1/deliveries")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":\"%s\"}".formatted(UUID.randomUUID())))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[0].code").value(DeliveryErrorCodes.DELIVERY_ALREADY_EXISTS.code()));
    }

    @Test
    @DisplayName("422 with field orderId when the order is not in the delivery phase")
    void givenOrderNotReady_whenRegistering_thenReturn422() throws Exception {
        when(deliveryFacade.register(any())).thenReturn(Result.failure(
            DeliveryRefusals.from(notificationWith(
                DeliveryErrorCodes.DELIVERY_ORDER_NOT_READY_FOR_DELIVERY, "Pedido não está na fase de entrega.", "orderId"))));

        mockMvc.perform(post("/api/v1/deliveries")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":\"%s\"}".formatted(UUID.randomUUID())))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[0].field").value("orderId"));
    }

    @Test
    @DisplayName("200 when getting a delivery by id")
    void givenExisting_whenGettingById_thenReturn200() throws Exception {
        when(deliveryFacade.getById(any())).thenReturn(Result.success(anEnRouteDelivery().buildResponse()));

        mockMvc.perform(get("/api/v1/deliveries/{id}", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("EN_ROUTE"));
    }

    @Test
    @DisplayName("404 when the delivery does not exist")
    void givenMissing_whenGettingById_thenReturn404() throws Exception {
        when(deliveryFacade.getById(any())).thenReturn(Result.failure(DeliveryRefusals.deliveryNotFound()));

        mockMvc.perform(get("/api/v1/deliveries/{id}", UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value(DeliveryErrorCodes.DELIVERY_NOT_FOUND.code()));
    }

    @Test
    @DisplayName("200 when getting a delivery by order id")
    void givenExisting_whenGettingByOrder_thenReturn200() throws Exception {
        when(deliveryFacade.getByOrder(any())).thenReturn(Result.success(anEnRouteDelivery().buildResponse()));

        mockMvc.perform(get("/api/v1/deliveries/by-order/{orderId}", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("EN_ROUTE"));
    }

    @Test
    @DisplayName("200 when listing deliveries filtered by status")
    void givenStatusFilter_whenListing_thenReturn200() throws Exception {
        when(deliveryFacade.list(any()))
            .thenReturn(Result.success(PageResult.of(List.of(anEnRouteDelivery().buildResponse()), 0, 20, 1)));

        mockMvc.perform(get("/api/v1/deliveries").param("status", "EN_ROUTE"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(1))
            .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("200 when dispatching a delivery")
    void givenAwaiting_whenDispatching_thenReturn200() throws Exception {
        when(deliveryFacade.dispatch(any())).thenReturn(Result.success(anEnRouteDelivery().buildResponse()));

        mockMvc.perform(post("/api/v1/deliveries/{id}/dispatch", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"courierId\":\"%s\"}".formatted(UUID.randomUUID())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("EN_ROUTE"));
    }

    @Test
    @DisplayName("422 when dispatching with an inactive courier")
    void givenInactiveCourier_whenDispatching_thenReturn422() throws Exception {
        when(deliveryFacade.dispatch(any())).thenReturn(Result.failure(
            DeliveryRefusals.from(notificationWith(DeliveryErrorCodes.DELIVERY_COURIER_INACTIVE, "Entregador está inativo.", "courierId"))));

        mockMvc.perform(post("/api/v1/deliveries/{id}/dispatch", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"courierId\":\"%s\"}".formatted(UUID.randomUUID())))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[0].field").value("courierId"));
    }

    @Test
    @DisplayName("409 when dispatching a delivery out of order")
    void givenWrongState_whenDispatching_thenReturn409() throws Exception {
        when(deliveryFacade.dispatch(any())).thenReturn(Result.failure(
            DeliveryRefusals.from(notificationWith(DeliveryErrorCodes.DELIVERY_TRANSITION_INVALID, "Transição inválida.", null))));

        mockMvc.perform(post("/api/v1/deliveries/{id}/dispatch", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"courierId\":\"%s\"}".formatted(UUID.randomUUID())))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[0].code").value(DeliveryErrorCodes.DELIVERY_TRANSITION_INVALID.code()));
    }

    @Test
    @DisplayName("200 when confirming a delivery")
    void givenEnRoute_whenDelivering_thenReturn200() throws Exception {
        when(deliveryFacade.confirmDelivery(any())).thenReturn(Result.success(aDeliveredDelivery().buildResponse()));

        mockMvc.perform(post("/api/v1/deliveries/{id}/deliver", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("DELIVERED"));
    }

    @Test
    @DisplayName("200 when failing a delivery")
    void givenEnRoute_whenFailing_thenReturn200() throws Exception {
        when(deliveryFacade.fail(any())).thenReturn(Result.success(aFailedDelivery().buildResponse()));

        mockMvc.perform(post("/api/v1/deliveries/{id}/fail", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"reason\":\"Cliente ausente\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("FAILED"));
    }

    @Test
    @DisplayName("422 when failing without a reason")
    void givenNoReason_whenFailing_thenReturn422() throws Exception {
        when(deliveryFacade.fail(any())).thenReturn(Result.failure(
            DeliveryRefusals.from(notificationWith(DeliveryErrorCodes.DELIVERY_FAIL_REASON_REQUIRED, "Motivo da falha é obrigatório.", "reason"))));

        mockMvc.perform(post("/api/v1/deliveries/{id}/fail", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"reason\":\"\"}"))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[0].field").value("reason"));
    }
}
