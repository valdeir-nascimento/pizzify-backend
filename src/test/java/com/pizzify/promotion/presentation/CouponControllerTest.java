package com.pizzify.promotion.presentation;

import com.pizzify.promotion.application.common.ApplyCouponResponse;
import com.pizzify.promotion.application.common.CouponResponse;
import com.pizzify.promotion.application.facade.PromotionFacade;
import com.pizzify.promotion.domain.enums.PromotionErrorCodes;
import com.pizzify.promotion.presentation.coupon.CouponController;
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

import static com.pizzify.promotion.application.common.PromotionRefusals.from;
import static com.pizzify.promotion.support.CouponTestDataBuilder.aCoupon;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CouponController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("CouponController")
class CouponControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    PromotionFacade promotionFacade;

    private String createPayload() {
        return """
            {"code":"PIZZA10","description":"Dez por cento","discountType":"PERCENTAGE","discountValue":10,
             "validFrom":"2026-12-01T00:00:00Z","validUntil":"2027-01-31T23:59:59Z",
             "minimumOrderTotal":50.00,"usageLimit":100}
            """;
    }

    private Notification notificationWith(PromotionErrorCodes code, String message, String field) {
        Notification notification = Notification.create();
        notification.append(ErrorMessage.of(code, message, field));
        return notification;
    }

    @Test
    @DisplayName("201 when creating a coupon")
    void givenValidBody_whenCreating_thenReturn201() throws Exception {
        CouponResponse response = aCoupon().withCode("PIZZA10").buildResponse();
        when(promotionFacade.create(any())).thenReturn(Result.success(response));

        mockMvc.perform(post("/api/v1/coupons").contentType(MediaType.APPLICATION_JSON).content(createPayload()))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.code").value("PIZZA10"))
            .andExpect(jsonPath("$.active").value(true))
            .andExpect(jsonPath("$.usageCount").value(0));
    }

    @Test
    @DisplayName("409 when the code is already taken")
    void givenDuplicatedCode_whenCreating_thenReturn409() throws Exception {
        when(promotionFacade.create(any())).thenReturn(Result.failure(from(notificationWith(
            PromotionErrorCodes.COUPON_CODE_ALREADY_EXISTS, "Já existe um cupom com esse código.", "code"))));

        mockMvc.perform(post("/api/v1/coupons").contentType(MediaType.APPLICATION_JSON).content(createPayload()))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[0].code").value(PromotionErrorCodes.COUPON_CODE_ALREADY_EXISTS.code()));
    }

    @Test
    @DisplayName("422 accumulating multiple validation errors")
    void givenMultipleInvalidFields_whenCreating_thenReturn422WithAllErrors() throws Exception {
        Notification notification = Notification.create();
        notification.append(ErrorMessage.of(PromotionErrorCodes.DISCOUNT_INVALID, "Desconto inválido.", "discountValue"));
        notification.append(ErrorMessage.of(PromotionErrorCodes.VALIDITY_WINDOW_INVALID, "Janela inválida.", "validUntil"));
        when(promotionFacade.create(any())).thenReturn(Result.failure(from(notification)));

        mockMvc.perform(post("/api/v1/coupons").contentType(MediaType.APPLICATION_JSON).content(createPayload()))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors.length()", greaterThanOrEqualTo(2)));
    }

    private String applyPayload(String orderId) {
        return """
            {"code":"PIZZA10","orderId":"%s"}
            """.formatted(orderId);
    }

    @Test
    @DisplayName("200 when applying a coupon to an order")
    void givenValidApply_whenApplying_thenReturn200() throws Exception {
        UUID orderId = UUID.randomUUID();
        ApplyCouponResponse response = new ApplyCouponResponse(
            UUID.randomUUID(), "PIZZA10", orderId,
            new BigDecimal("80.00"), new BigDecimal("8.00"), new BigDecimal("72.00"), Instant.now());
        when(promotionFacade.apply(any())).thenReturn(Result.success(response));

        mockMvc.perform(post("/api/v1/coupons/apply").contentType(MediaType.APPLICATION_JSON).content(applyPayload(orderId.toString())))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.couponCode").value("PIZZA10"))
            .andExpect(jsonPath("$.discountAmount").value(8.00))
            .andExpect(jsonPath("$.finalTotal").value(72.00));
    }

    @Test
    @DisplayName("404 when the order does not exist")
    void givenMissingOrder_whenApplying_thenReturn404() throws Exception {
        when(promotionFacade.apply(any())).thenReturn(Result.failure(from(notificationWith(
            PromotionErrorCodes.ORDER_NOT_FOUND, "Pedido não encontrado.", null))));

        mockMvc.perform(post("/api/v1/coupons/apply").contentType(MediaType.APPLICATION_JSON).content(applyPayload(UUID.randomUUID().toString())))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value(PromotionErrorCodes.ORDER_NOT_FOUND.code()));
    }

    @Test
    @DisplayName("409 when the order is not RECEIVED")
    void givenNotReceived_whenApplying_thenReturn409() throws Exception {
        when(promotionFacade.apply(any())).thenReturn(Result.failure(from(notificationWith(
            PromotionErrorCodes.ORDER_NOT_RECEIVED, "O pedido não está no status 'recebido'.", null))));

        mockMvc.perform(post("/api/v1/coupons/apply").contentType(MediaType.APPLICATION_JSON).content(applyPayload(UUID.randomUUID().toString())))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[0].code").value(PromotionErrorCodes.ORDER_NOT_RECEIVED.code()));
    }

    @Test
    @DisplayName("409 when the order already has a coupon applied")
    void givenDuplicateApplication_whenApplying_thenReturn409() throws Exception {
        when(promotionFacade.apply(any())).thenReturn(Result.failure(from(notificationWith(
            PromotionErrorCodes.COUPON_APPLICATION_DUPLICATE, "Este pedido já tem um cupom aplicado.", null))));

        mockMvc.perform(post("/api/v1/coupons/apply").contentType(MediaType.APPLICATION_JSON).content(applyPayload(UUID.randomUUID().toString())))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[0].code").value(PromotionErrorCodes.COUPON_APPLICATION_DUPLICATE.code()));
    }

    @Test
    @DisplayName("409 concurrent_modification when a race is detected")
    void givenConcurrentApplication_whenApplying_thenReturn409() throws Exception {
        when(promotionFacade.apply(any())).thenThrow(
            new ObjectOptimisticLockingFailureException(Object.class, UUID.randomUUID()));

        mockMvc.perform(post("/api/v1/coupons/apply").contentType(MediaType.APPLICATION_JSON).content(applyPayload(UUID.randomUUID().toString())))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[0].code").value("concurrent_modification"));
    }

    @Test
    @DisplayName("422 when the coupon is ineligible")
    void givenIneligibleCoupon_whenApplying_thenReturn422() throws Exception {
        when(promotionFacade.apply(any())).thenReturn(Result.failure(from(notificationWith(
            PromotionErrorCodes.COUPON_INACTIVE, "O cupom está inativo.", null))));

        mockMvc.perform(post("/api/v1/coupons/apply").contentType(MediaType.APPLICATION_JSON).content(applyPayload(UUID.randomUUID().toString())))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[0].code").value(PromotionErrorCodes.VALIDATION_FAILED.code()));
    }

    @Test
    @DisplayName("200 when getting a coupon by id")
    void givenExistingId_whenGettingById_thenReturn200() throws Exception {
        CouponResponse response = aCoupon().withCode("PIZZA10").buildResponse();
        when(promotionFacade.getById(any())).thenReturn(Result.success(response));

        mockMvc.perform(get("/api/v1/coupons/{id}", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("PIZZA10"));
    }

    @Test
    @DisplayName("404 when the coupon id does not exist")
    void givenMissingId_whenGettingById_thenReturn404() throws Exception {
        when(promotionFacade.getById(any())).thenReturn(Result.failure(from(notificationWith(
            PromotionErrorCodes.COUPON_NOT_FOUND, "Cupom não encontrado.", null))));

        mockMvc.perform(get("/api/v1/coupons/{id}", UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value(PromotionErrorCodes.COUPON_NOT_FOUND.code()));
    }

    @Test
    @DisplayName("200 when getting a coupon by code")
    void givenExistingCode_whenGettingByCode_thenReturn200() throws Exception {
        CouponResponse response = aCoupon().withCode("PIZZA10").buildResponse();
        when(promotionFacade.getByCode(any())).thenReturn(Result.success(response));

        mockMvc.perform(get("/api/v1/coupons/by-code/{code}", "PIZZA10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("PIZZA10"));
    }

    @Test
    @DisplayName("404 when no coupon has the code")
    void givenMissingCode_whenGettingByCode_thenReturn404() throws Exception {
        when(promotionFacade.getByCode(any())).thenReturn(Result.failure(from(notificationWith(
            PromotionErrorCodes.COUPON_NOT_FOUND, "Cupom não encontrado.", null))));

        mockMvc.perform(get("/api/v1/coupons/by-code/{code}", "VERAO20"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value(PromotionErrorCodes.COUPON_NOT_FOUND.code()));
    }

    @Test
    @DisplayName("200 listing coupons filtered by state and validity")
    void givenFilters_whenListing_thenReturn200() throws Exception {
        CouponResponse response = aCoupon().withCode("PIZZA10").buildResponse();
        when(promotionFacade.list(any()))
            .thenReturn(Result.success(PageResult.of(List.of(response), 0, 20, 1)));

        mockMvc.perform(get("/api/v1/coupons").param("state", "ACTIVE").param("validity", "CURRENT"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].code").value("PIZZA10"))
            .andExpect(jsonPath("$.totalElements").value(1));
    }

    private String updatePayload() {
        return """
            {"description":"Nova descrição","discountType":"PERCENTAGE","discountValue":15,
             "validFrom":"2026-12-01T00:00:00Z","validUntil":"2027-01-31T23:59:59Z",
             "minimumOrderTotal":60.00,"usageLimit":50}
            """;
    }

    @Test
    @DisplayName("200 when updating a coupon")
    void givenValidUpdate_whenUpdating_thenReturn200() throws Exception {
        CouponResponse response = aCoupon().withCode("PIZZA10").withDescription("Nova descrição").buildResponse();
        when(promotionFacade.update(any())).thenReturn(Result.success(response));

        mockMvc.perform(put("/api/v1/coupons/{id}", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON).content(updatePayload()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("PIZZA10"))
            .andExpect(jsonPath("$.description").value("Nova descrição"));
    }

    @Test
    @DisplayName("404 when updating a coupon that does not exist")
    void givenMissingId_whenUpdating_thenReturn404() throws Exception {
        when(promotionFacade.update(any())).thenReturn(Result.failure(from(notificationWith(
            PromotionErrorCodes.COUPON_NOT_FOUND, "Cupom não encontrado.", null))));

        mockMvc.perform(put("/api/v1/coupons/{id}", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON).content(updatePayload()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value(PromotionErrorCodes.COUPON_NOT_FOUND.code()));
    }

    @Test
    @DisplayName("422 when the update has invalid fields")
    void givenInvalidUpdate_whenUpdating_thenReturn422() throws Exception {
        when(promotionFacade.update(any())).thenReturn(Result.failure(from(notificationWith(
            PromotionErrorCodes.DISCOUNT_INVALID, "Desconto inválido.", "discountValue"))));

        mockMvc.perform(put("/api/v1/coupons/{id}", UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON).content(updatePayload()))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[0].code").value(PromotionErrorCodes.VALIDATION_FAILED.code()));
    }

    @Test
    @DisplayName("200 when deactivating a coupon")
    void givenActiveCoupon_whenDeactivating_thenReturn200() throws Exception {
        CouponResponse response = aCoupon().withCode("PIZZA10").inactive().buildResponse();
        when(promotionFacade.deactivate(any())).thenReturn(Result.success(response));

        mockMvc.perform(post("/api/v1/coupons/{id}/deactivate", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.active").value(false));
    }

    @Test
    @DisplayName("404 when deactivating a coupon that does not exist")
    void givenMissingId_whenDeactivating_thenReturn404() throws Exception {
        when(promotionFacade.deactivate(any())).thenReturn(Result.failure(from(notificationWith(
            PromotionErrorCodes.COUPON_NOT_FOUND, "Cupom não encontrado.", null))));

        mockMvc.perform(post("/api/v1/coupons/{id}/deactivate", UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value(PromotionErrorCodes.COUPON_NOT_FOUND.code()));
    }

    @Test
    @DisplayName("409 when the coupon is already inactive")
    void givenAlreadyInactive_whenDeactivating_thenReturn409() throws Exception {
        when(promotionFacade.deactivate(any())).thenReturn(Result.failure(from(notificationWith(
            PromotionErrorCodes.COUPON_ALREADY_INACTIVE, "O cupom já está inativo.", null))));

        mockMvc.perform(post("/api/v1/coupons/{id}/deactivate", UUID.randomUUID()))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[0].code").value(PromotionErrorCodes.COUPON_ALREADY_INACTIVE.code()));
    }
}
