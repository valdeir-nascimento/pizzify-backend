package com.pizzify.payment.presentation;

import com.pizzify.payment.application.common.PaymentRefusals;
import com.pizzify.payment.application.facade.PaymentFacade;
import com.pizzify.payment.domain.enums.PaymentErrorCodes;
import com.pizzify.payment.presentation.payment.PaymentController;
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

import static com.pizzify.payment.support.PaymentTestDataBuilder.aFailedPayment;
import static com.pizzify.payment.support.PaymentTestDataBuilder.aPaidPayment;
import static com.pizzify.payment.support.PaymentTestDataBuilder.aPendingPayment;
import static com.pizzify.payment.support.PaymentTestDataBuilder.aRefundedPayment;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PaymentController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("PaymentController")
class PaymentControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    PaymentFacade paymentFacade;

    private Notification notificationWith(PaymentErrorCodes code, String message, String field) {
        Notification notification = Notification.create();
        notification.append(ErrorMessage.of(code, message, field));
        return notification;
    }

    private String registerBody(String method) {
        return "{\"orderId\":\"%s\",\"method\":\"%s\"}".formatted(UUID.randomUUID(), method);
    }

    // ----- register -----------------------------------------------------------------------------

    @Test
    @DisplayName("201 when registering a payment")
    void givenValidBody_whenRegistering_thenReturn201() throws Exception {
        when(paymentFacade.register(any())).thenReturn(Result.success(aPendingPayment().buildResponse()));

        mockMvc.perform(post("/api/v1/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registerBody("PIX")))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("PENDING"))
            .andExpect(jsonPath("$.amount").exists())
            .andExpect(jsonPath("$.method").value("PIX"))
            .andExpect(jsonPath("$.registeredAt").exists());
    }

    @Test
    @DisplayName("422 with field orderId when the order does not exist")
    void givenMissingOrder_whenRegistering_thenReturn422() throws Exception {
        when(paymentFacade.register(any())).thenReturn(Result.failure(
            PaymentRefusals.from(notificationWith(PaymentErrorCodes.PAYMENT_ORDER_NOT_FOUND, "Pedido não encontrado.", "orderId"))));

        mockMvc.perform(post("/api/v1/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registerBody("PIX")))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[0].field").value("orderId"));
    }

    @Test
    @DisplayName("400 when the payment method is outside the enum")
    void givenInvalidMethod_whenRegistering_thenReturn400() throws Exception {
        mockMvc.perform(post("/api/v1/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registerBody("BITCOIN")))
            .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("409 when a payment already exists for the order")
    void givenExistingPayment_whenRegistering_thenReturn409() throws Exception {
        when(paymentFacade.register(any())).thenReturn(Result.failure(
            PaymentRefusals.from(notificationWith(PaymentErrorCodes.PAYMENT_ALREADY_EXISTS, "Já existe pagamento.", "orderId"))));

        mockMvc.perform(post("/api/v1/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registerBody("PIX")))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[0].code").value(PaymentErrorCodes.PAYMENT_ALREADY_EXISTS.code()));
    }

    // ----- confirm ------------------------------------------------------------------------------

    @Test
    @DisplayName("200 when confirming a payment")
    void givenPending_whenConfirming_thenReturn200() throws Exception {
        when(paymentFacade.confirm(any())).thenReturn(Result.success(aPaidPayment().buildResponse()));

        mockMvc.perform(post("/api/v1/payments/{id}/confirm", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("PAID"));
    }

    @Test
    @DisplayName("404 when confirming a payment that does not exist")
    void givenMissing_whenConfirming_thenReturn404() throws Exception {
        when(paymentFacade.confirm(any())).thenReturn(Result.failure(PaymentRefusals.paymentNotFound()));

        mockMvc.perform(post("/api/v1/payments/{id}/confirm", UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value(PaymentErrorCodes.PAYMENT_NOT_FOUND.code()));
    }

    @Test
    @DisplayName("409 when confirming out of order")
    void givenWrongState_whenConfirming_thenReturn409() throws Exception {
        when(paymentFacade.confirm(any())).thenReturn(Result.failure(
            PaymentRefusals.from(notificationWith(PaymentErrorCodes.PAYMENT_TRANSITION_INVALID, "Transição inválida.", null))));

        mockMvc.perform(post("/api/v1/payments/{id}/confirm", UUID.randomUUID()))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[0].code").value(PaymentErrorCodes.PAYMENT_TRANSITION_INVALID.code()));
    }

    // ----- fail / retry -------------------------------------------------------------------------

    @Test
    @DisplayName("200 when failing a payment")
    void givenPending_whenFailing_thenReturn200() throws Exception {
        when(paymentFacade.fail(any())).thenReturn(Result.success(aFailedPayment().buildResponse()));

        mockMvc.perform(post("/api/v1/payments/{id}/fail", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"reason\":\"Cartão recusado\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("FAILED"));
    }

    @Test
    @DisplayName("422 when failing without a reason")
    void givenNoReason_whenFailing_thenReturn422() throws Exception {
        when(paymentFacade.fail(any())).thenReturn(Result.failure(
            PaymentRefusals.from(notificationWith(PaymentErrorCodes.PAYMENT_FAIL_REASON_REQUIRED, "Motivo da falha é obrigatório.", "reason"))));

        mockMvc.perform(post("/api/v1/payments/{id}/fail", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"reason\":\"\"}"))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[0].field").value("reason"));
    }

    @Test
    @DisplayName("409 when failing out of order")
    void givenWrongState_whenFailing_thenReturn409() throws Exception {
        when(paymentFacade.fail(any())).thenReturn(Result.failure(
            PaymentRefusals.from(notificationWith(PaymentErrorCodes.PAYMENT_TRANSITION_INVALID, "Transição inválida.", null))));

        mockMvc.perform(post("/api/v1/payments/{id}/fail", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"reason\":\"x\"}"))
            .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("200 when retrying a failed payment")
    void givenFailed_whenRetrying_thenReturn200() throws Exception {
        when(paymentFacade.retry(any())).thenReturn(Result.success(aPendingPayment().buildResponse()));

        mockMvc.perform(post("/api/v1/payments/{id}/retry", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    @DisplayName("409 when retrying a payment that is not FAILED")
    void givenWrongState_whenRetrying_thenReturn409() throws Exception {
        when(paymentFacade.retry(any())).thenReturn(Result.failure(
            PaymentRefusals.from(notificationWith(PaymentErrorCodes.PAYMENT_TRANSITION_INVALID, "Transição inválida.", null))));

        mockMvc.perform(post("/api/v1/payments/{id}/retry", UUID.randomUUID()))
            .andExpect(status().isConflict());
    }

    // ----- refund -------------------------------------------------------------------------------

    @Test
    @DisplayName("200 when refunding a paid payment")
    void givenPaid_whenRefunding_thenReturn200() throws Exception {
        when(paymentFacade.refund(any())).thenReturn(Result.success(aRefundedPayment().buildResponse()));

        mockMvc.perform(post("/api/v1/payments/{id}/refund", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"reason\":\"Pedido cancelado\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("REFUNDED"));
    }

    @Test
    @DisplayName("422 when refunding without a reason")
    void givenNoReason_whenRefunding_thenReturn422() throws Exception {
        when(paymentFacade.refund(any())).thenReturn(Result.failure(
            PaymentRefusals.from(notificationWith(PaymentErrorCodes.PAYMENT_REFUND_REASON_REQUIRED, "Motivo do estorno é obrigatório.", "reason"))));

        mockMvc.perform(post("/api/v1/payments/{id}/refund", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"reason\":\"\"}"))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[0].field").value("reason"));
    }

    @Test
    @DisplayName("409 when refunding a payment that is not PAID")
    void givenWrongState_whenRefunding_thenReturn409() throws Exception {
        when(paymentFacade.refund(any())).thenReturn(Result.failure(
            PaymentRefusals.from(notificationWith(PaymentErrorCodes.PAYMENT_TRANSITION_INVALID, "Transição inválida.", null))));

        mockMvc.perform(post("/api/v1/payments/{id}/refund", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"reason\":\"x\"}"))
            .andExpect(status().isConflict());
    }

    // ----- queries ------------------------------------------------------------------------------

    @Test
    @DisplayName("200 when getting a payment by id")
    void givenExisting_whenGettingById_thenReturn200() throws Exception {
        when(paymentFacade.getById(any())).thenReturn(Result.success(aPaidPayment().buildResponse()));

        mockMvc.perform(get("/api/v1/payments/{id}", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("PAID"));
    }

    @Test
    @DisplayName("404 when the payment does not exist")
    void givenMissing_whenGettingById_thenReturn404() throws Exception {
        when(paymentFacade.getById(any())).thenReturn(Result.failure(PaymentRefusals.paymentNotFound()));

        mockMvc.perform(get("/api/v1/payments/{id}", UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value(PaymentErrorCodes.PAYMENT_NOT_FOUND.code()));
    }

    @Test
    @DisplayName("200 when getting a payment by order id")
    void givenExisting_whenGettingByOrder_thenReturn200() throws Exception {
        when(paymentFacade.getByOrder(any())).thenReturn(Result.success(aPaidPayment().buildResponse()));

        mockMvc.perform(get("/api/v1/payments/by-order/{orderId}", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("PAID"));
    }

    @Test
    @DisplayName("404 when the order has no payment")
    void givenMissing_whenGettingByOrder_thenReturn404() throws Exception {
        when(paymentFacade.getByOrder(any())).thenReturn(Result.failure(PaymentRefusals.paymentNotFound()));

        mockMvc.perform(get("/api/v1/payments/by-order/{orderId}", UUID.randomUUID()))
            .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("200 when listing payments filtered by status and method")
    void givenFilters_whenListing_thenReturn200() throws Exception {
        when(paymentFacade.list(any()))
            .thenReturn(Result.success(PageResult.of(List.of(aPendingPayment().buildResponse()), 0, 20, 1)));

        mockMvc.perform(get("/api/v1/payments").param("status", "PENDING").param("method", "PIX"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(1))
            .andExpect(jsonPath("$.totalElements").value(1));
    }
}
