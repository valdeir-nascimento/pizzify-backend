package com.pizzify.notification.presentation;

import com.pizzify.notification.application.common.NotificationRefusals;
import com.pizzify.notification.application.facade.NotificationFacade;
import com.pizzify.notification.domain.enums.NotificationErrorCodes;
import com.pizzify.notification.presentation.notification.NotificationController;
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

import static com.pizzify.notification.support.NotificationTestDataBuilder.aFailedNotification;
import static com.pizzify.notification.support.NotificationTestDataBuilder.aSentNotification;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NotificationController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("NotificationController")
class NotificationControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    NotificationFacade notificationFacade;

    private Notification notificationWith(NotificationErrorCodes code, String message, String field) {
        Notification notification = Notification.create();
        notification.append(ErrorMessage.of(code, message, field));
        return notification;
    }

    private String sendBody(String channel) {
        return "{\"orderId\":\"%s\",\"event\":\"ORDER_CONFIRMED\",\"channel\":\"%s\"}".formatted(UUID.randomUUID(), channel);
    }

    // ----- send ---------------------------------------------------------------------------------

    @Test
    @DisplayName("201 when sending a notification (SENT)")
    void givenValidBody_whenSending_thenReturn201Sent() throws Exception {
        when(notificationFacade.send(any())).thenReturn(Result.success(aSentNotification().buildResponse()));

        mockMvc.perform(post("/api/v1/notifications")
                .contentType(MediaType.APPLICATION_JSON)
                .content(sendBody("EMAIL")))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("SENT"))
            .andExpect(jsonPath("$.attemptCount").value(1));
    }

    @Test
    @DisplayName("201 when the send fails (FAILED persisted, failure-as-data)")
    void givenSenderFails_whenSending_thenReturn201Failed() throws Exception {
        when(notificationFacade.send(any())).thenReturn(Result.success(aFailedNotification().buildResponse()));

        mockMvc.perform(post("/api/v1/notifications")
                .contentType(MediaType.APPLICATION_JSON)
                .content(sendBody("EMAIL")))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("FAILED"));
    }

    @Test
    @DisplayName("404 when the order does not exist")
    void givenMissingOrder_whenSending_thenReturn404() throws Exception {
        when(notificationFacade.send(any())).thenReturn(Result.failure(
            NotificationRefusals.from(notificationWith(NotificationErrorCodes.NOTIFICATION_ORDER_NOT_FOUND, "Pedido não encontrado.", "orderId"))));

        mockMvc.perform(post("/api/v1/notifications")
                .contentType(MediaType.APPLICATION_JSON)
                .content(sendBody("EMAIL")))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value(NotificationErrorCodes.NOTIFICATION_ORDER_NOT_FOUND.code()));
    }

    @Test
    @DisplayName("409 when the combination already exists")
    void givenDuplicate_whenSending_thenReturn409() throws Exception {
        when(notificationFacade.send(any())).thenReturn(Result.failure(
            NotificationRefusals.from(notificationWith(NotificationErrorCodes.NOTIFICATION_DUPLICATE, "Já existe aviso.", "orderId"))));

        mockMvc.perform(post("/api/v1/notifications")
                .contentType(MediaType.APPLICATION_JSON)
                .content(sendBody("EMAIL")))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[0].code").value(NotificationErrorCodes.NOTIFICATION_DUPLICATE.code()));
    }

    @Test
    @DisplayName("422 with field channel when the channel contact is missing")
    void givenContactMissing_whenSending_thenReturn422() throws Exception {
        when(notificationFacade.send(any())).thenReturn(Result.failure(
            NotificationRefusals.from(notificationWith(NotificationErrorCodes.NOTIFICATION_CONTACT_MISSING, "Sem contato do canal.", "channel"))));

        mockMvc.perform(post("/api/v1/notifications")
                .contentType(MediaType.APPLICATION_JSON)
                .content(sendBody("EMAIL")))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[0].field").value("channel"));
    }

    @Test
    @DisplayName("400 when the channel is outside the enum")
    void givenInvalidChannel_whenSending_thenReturn400() throws Exception {
        mockMvc.perform(post("/api/v1/notifications")
                .contentType(MediaType.APPLICATION_JSON)
                .content(sendBody("WHATSAPP")))
            .andExpect(status().isBadRequest());
    }

    // ----- retry --------------------------------------------------------------------------------

    @Test
    @DisplayName("200 when retrying a failed notification")
    void givenFailed_whenRetrying_thenReturn200() throws Exception {
        when(notificationFacade.retry(any())).thenReturn(Result.success(aSentNotification().buildResponse()));

        mockMvc.perform(post("/api/v1/notifications/{id}/retry", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("SENT"));
    }

    @Test
    @DisplayName("404 when retrying a notification that does not exist")
    void givenMissing_whenRetrying_thenReturn404() throws Exception {
        when(notificationFacade.retry(any())).thenReturn(Result.failure(NotificationRefusals.notificationNotFound()));

        mockMvc.perform(post("/api/v1/notifications/{id}/retry", UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value(NotificationErrorCodes.NOTIFICATION_NOT_FOUND.code()));
    }

    @Test
    @DisplayName("409 when retrying a notification that is already SENT")
    void givenSent_whenRetrying_thenReturn409() throws Exception {
        when(notificationFacade.retry(any())).thenReturn(Result.failure(
            NotificationRefusals.from(notificationWith(NotificationErrorCodes.NOTIFICATION_ALREADY_SENT, "Já enviado.", null))));

        mockMvc.perform(post("/api/v1/notifications/{id}/retry", UUID.randomUUID()))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[0].code").value(NotificationErrorCodes.NOTIFICATION_ALREADY_SENT.code()));
    }

    // ----- queries ------------------------------------------------------------------------------

    @Test
    @DisplayName("200 when getting a notification by id")
    void givenExisting_whenGettingById_thenReturn200() throws Exception {
        when(notificationFacade.getById(any())).thenReturn(Result.success(aSentNotification().buildResponse()));

        mockMvc.perform(get("/api/v1/notifications/{id}", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("SENT"));
    }

    @Test
    @DisplayName("404 when the notification does not exist")
    void givenMissing_whenGettingById_thenReturn404() throws Exception {
        when(notificationFacade.getById(any())).thenReturn(Result.failure(NotificationRefusals.notificationNotFound()));

        mockMvc.perform(get("/api/v1/notifications/{id}", UUID.randomUUID()))
            .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("200 listing a given order's notifications (array)")
    void givenOrderId_whenListing_thenReturnArray() throws Exception {
        when(notificationFacade.listByOrder(any()))
            .thenReturn(Result.success(List.of(aSentNotification().buildResponse())));

        mockMvc.perform(get("/api/v1/notifications").param("orderId", UUID.randomUUID().toString()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    @DisplayName("200 listing notifications filtered by status (page)")
    void givenFilters_whenListing_thenReturnPage() throws Exception {
        when(notificationFacade.list(any()))
            .thenReturn(Result.success(PageResult.of(List.of(aSentNotification().buildResponse()), 0, 20, 1)));

        mockMvc.perform(get("/api/v1/notifications").param("status", "SENT"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(1))
            .andExpect(jsonPath("$.totalElements").value(1));
    }
}
