package com.pizzify.delivery.presentation;

import com.pizzify.delivery.application.common.CourierRefusals;
import com.pizzify.delivery.application.facade.CourierFacade;
import com.pizzify.delivery.domain.enums.DeliveryErrorCodes;
import com.pizzify.delivery.presentation.courier.CourierController;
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

import static com.pizzify.delivery.support.CourierTestDataBuilder.anActiveCourier;
import static com.pizzify.delivery.support.CourierTestDataBuilder.anInactiveCourier;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CourierController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("CourierController")
class CourierControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    CourierFacade courierFacade;

    private Notification notificationWith(DeliveryErrorCodes code, String message, String field) {
        Notification notification = Notification.create();
        notification.append(ErrorMessage.of(code, message, field));
        return notification;
    }

    @Test
    @DisplayName("201 when registering a courier")
    void givenValidBody_whenRegistering_thenReturn201() throws Exception {
        when(courierFacade.register(any())).thenReturn(Result.success(anActiveCourier().buildResponse()));

        mockMvc.perform(post("/api/v1/couriers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"João\",\"phone\":\"11988887777\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    @DisplayName("422 when registering an invalid courier")
    void givenInvalidBody_whenRegistering_thenReturn422() throws Exception {
        when(courierFacade.register(any())).thenReturn(Result.failure(
            CourierRefusals.from(notificationWith(DeliveryErrorCodes.COURIER_PHONE_INVALID, "Telefone inválido.", "phone"))));

        mockMvc.perform(post("/api/v1/couriers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"João\",\"phone\":\"123\"}"))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[0].field").value("phone"));
    }

    @Test
    @DisplayName("200 when listing couriers")
    void whenListing_thenReturn200() throws Exception {
        when(courierFacade.list(any()))
            .thenReturn(Result.success(PageResult.of(List.of(anActiveCourier().buildResponse()), 0, 20, 1)));

        mockMvc.perform(get("/api/v1/couriers"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(1))
            .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("200 when getting a courier by id")
    void givenExisting_whenGettingById_thenReturn200() throws Exception {
        when(courierFacade.getById(any())).thenReturn(Result.success(anActiveCourier().buildResponse()));

        mockMvc.perform(get("/api/v1/couriers/{id}", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    @DisplayName("404 when the courier does not exist")
    void givenMissing_whenGettingById_thenReturn404() throws Exception {
        when(courierFacade.getById(any())).thenReturn(Result.failure(CourierRefusals.courierNotFound()));

        mockMvc.perform(get("/api/v1/couriers/{id}", UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value(DeliveryErrorCodes.COURIER_NOT_FOUND.code()));
    }

    @Test
    @DisplayName("200 when deactivating a courier")
    void givenExisting_whenDeactivating_thenReturn200() throws Exception {
        when(courierFacade.deactivate(any())).thenReturn(Result.success(anInactiveCourier().buildResponse()));

        mockMvc.perform(post("/api/v1/couriers/{id}/deactivate", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.active").value(false));
    }

    @Test
    @DisplayName("404 when deactivating an inexistent courier")
    void givenMissing_whenDeactivating_thenReturn404() throws Exception {
        when(courierFacade.deactivate(any())).thenReturn(Result.failure(CourierRefusals.courierNotFound()));

        mockMvc.perform(post("/api/v1/couriers/{id}/deactivate", UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value(DeliveryErrorCodes.COURIER_NOT_FOUND.code()));
    }
}
