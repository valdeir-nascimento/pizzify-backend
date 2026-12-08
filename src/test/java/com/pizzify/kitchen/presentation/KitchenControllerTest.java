package com.pizzify.kitchen.presentation;

import com.pizzify.kitchen.application.common.KitchenRefusals;
import com.pizzify.kitchen.application.common.KitchenTicketResponse;
import com.pizzify.kitchen.application.facade.KitchenFacade;
import com.pizzify.kitchen.domain.enums.KitchenErrorCodes;
import com.pizzify.kitchen.domain.enums.ProductionStatus;
import com.pizzify.kitchen.presentation.kitchen.KitchenController;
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

import static com.pizzify.kitchen.support.KitchenTicketTestDataBuilder.aQueuedTicket;
import static com.pizzify.kitchen.support.KitchenTicketTestDataBuilder.anInProgressTicket;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(KitchenController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("KitchenController")
class KitchenControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    KitchenFacade kitchenFacade;

    private String openPayload() {
        return "{\"orderId\":\"%s\"}".formatted(UUID.randomUUID());
    }

    private Notification notificationWith(KitchenErrorCodes code, String message, String field) {
        Notification notification = Notification.create();
        notification.append(ErrorMessage.of(code, message, field));
        return notification;
    }

    private KitchenTicketResponse readyResponse() {
        return aQueuedTicket().withStatus(ProductionStatus.READY).buildResponse();
    }

    @Test
    @DisplayName("201 when opening a ticket")
    void givenValidBody_whenOpening_thenReturn201() throws Exception {
        when(kitchenFacade.open(any())).thenReturn(Result.success(aQueuedTicket().buildResponse()));

        mockMvc.perform(post("/api/v1/kitchen/tickets").contentType(MediaType.APPLICATION_JSON).content(openPayload()))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("QUEUED"))
            .andExpect(jsonPath("$.items.length()").value(1));
    }

    @Test
    @DisplayName("422 with field orderId when the order is not in preparation")
    void givenOrderNotPreparing_whenOpening_thenReturn422() throws Exception {
        when(kitchenFacade.open(any())).thenReturn(Result.failure(
            KitchenRefusals.from(notificationWith(KitchenErrorCodes.KITCHEN_ORDER_NOT_PREPARING, "Pedido não está em preparo.", "orderId"))));

        mockMvc.perform(post("/api/v1/kitchen/tickets").contentType(MediaType.APPLICATION_JSON).content(openPayload()))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[0].field").value("orderId"));
    }

    @Test
    @DisplayName("409 when a ticket already exists for the order")
    void givenExistingTicket_whenOpening_thenReturn409() throws Exception {
        when(kitchenFacade.open(any())).thenReturn(Result.failure(
            KitchenRefusals.from(notificationWith(KitchenErrorCodes.KITCHEN_TICKET_ALREADY_EXISTS, "Já existe comanda.", "orderId"))));

        mockMvc.perform(post("/api/v1/kitchen/tickets").contentType(MediaType.APPLICATION_JSON).content(openPayload()))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[0].code").value(KitchenErrorCodes.KITCHEN_TICKET_ALREADY_EXISTS.code()));
    }

    @Test
    @DisplayName("200 when getting a ticket by id")
    void givenExistingTicket_whenGettingById_thenReturn200() throws Exception {
        when(kitchenFacade.getById(any())).thenReturn(Result.success(aQueuedTicket().buildResponse()));

        mockMvc.perform(get("/api/v1/kitchen/tickets/{id}", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("QUEUED"));
    }

    @Test
    @DisplayName("404 when the ticket does not exist")
    void givenMissingTicket_whenGettingById_thenReturn404() throws Exception {
        when(kitchenFacade.getById(any())).thenReturn(Result.failure(KitchenRefusals.ticketNotFound()));

        mockMvc.perform(get("/api/v1/kitchen/tickets/{id}", UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value(KitchenErrorCodes.KITCHEN_TICKET_NOT_FOUND.code()));
    }

    @Test
    @DisplayName("200 when getting a ticket by order id")
    void givenExistingTicket_whenGettingByOrder_thenReturn200() throws Exception {
        when(kitchenFacade.getByOrder(any())).thenReturn(Result.success(aQueuedTicket().buildResponse()));

        mockMvc.perform(get("/api/v1/kitchen/tickets/by-order/{orderId}", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("QUEUED"));
    }

    @Test
    @DisplayName("404 when no ticket exists for the order")
    void givenNoTicketForOrder_whenGettingByOrder_thenReturn404() throws Exception {
        when(kitchenFacade.getByOrder(any())).thenReturn(Result.failure(KitchenRefusals.ticketNotFound()));

        mockMvc.perform(get("/api/v1/kitchen/tickets/by-order/{orderId}", UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value(KitchenErrorCodes.KITCHEN_TICKET_NOT_FOUND.code()));
    }

    @Test
    @DisplayName("200 when listing the production queue filtered by status")
    void givenStatusFilter_whenListingQueue_thenReturn200() throws Exception {
        when(kitchenFacade.queue(any()))
            .thenReturn(Result.success(PageResult.of(List.of(aQueuedTicket().buildResponse()), 0, 20, 1)));

        mockMvc.perform(get("/api/v1/kitchen/tickets").param("status", "QUEUED"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(1))
            .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("200 when starting preparation")
    void givenTicket_whenStarting_thenReturn200() throws Exception {
        when(kitchenFacade.start(any())).thenReturn(Result.success(anInProgressTicket().buildResponse()));

        mockMvc.perform(post("/api/v1/kitchen/tickets/{id}/start", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    @DisplayName("409 when starting out of order")
    void givenWrongState_whenStarting_thenReturn409() throws Exception {
        when(kitchenFacade.start(any())).thenReturn(Result.failure(
            KitchenRefusals.from(notificationWith(KitchenErrorCodes.KITCHEN_TRANSITION_INVALID, "Transição inválida.", null))));

        mockMvc.perform(post("/api/v1/kitchen/tickets/{id}/start", UUID.randomUUID()))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[0].code").value(KitchenErrorCodes.KITCHEN_TRANSITION_INVALID.code()));
    }

    @Test
    @DisplayName("200 when marking a ticket ready")
    void givenTicket_whenMarkingReady_thenReturn200() throws Exception {
        when(kitchenFacade.ready(any())).thenReturn(Result.success(readyResponse()));

        mockMvc.perform(post("/api/v1/kitchen/tickets/{id}/ready", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("READY"));
    }

    @Test
    @DisplayName("404 when marking ready an inexistent ticket")
    void givenMissingTicket_whenMarkingReady_thenReturn404() throws Exception {
        when(kitchenFacade.ready(any())).thenReturn(Result.failure(KitchenRefusals.ticketNotFound()));

        mockMvc.perform(post("/api/v1/kitchen/tickets/{id}/ready", UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value(KitchenErrorCodes.KITCHEN_TICKET_NOT_FOUND.code()));
    }

    @Test
    @DisplayName("200 when cancelling a ticket")
    void givenTicket_whenCancelling_thenReturn200() throws Exception {
        when(kitchenFacade.cancel(any()))
            .thenReturn(Result.success(aQueuedTicket().withStatus(ProductionStatus.CANCELLED).buildResponse()));

        mockMvc.perform(post("/api/v1/kitchen/tickets/{id}/cancel", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    @DisplayName("409 when cancelling outside the window")
    void givenReadyTicket_whenCancelling_thenReturn409() throws Exception {
        when(kitchenFacade.cancel(any())).thenReturn(Result.failure(
            KitchenRefusals.from(notificationWith(KitchenErrorCodes.KITCHEN_CANCEL_NOT_ALLOWED, "Fora da janela.", null))));

        mockMvc.perform(post("/api/v1/kitchen/tickets/{id}/cancel", UUID.randomUUID()))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[0].code").value(KitchenErrorCodes.KITCHEN_CANCEL_NOT_ALLOWED.code()));
    }
}
