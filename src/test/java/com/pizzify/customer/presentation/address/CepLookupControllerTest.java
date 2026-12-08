package com.pizzify.customer.presentation.address;

import com.pizzify.customer.application.address.facade.CustomerAddressFacade;
import com.pizzify.customer.application.address.lookup.CepLookupResponse;
import com.pizzify.customer.application.common.CustomerRefusals;
import com.pizzify.customer.domain.enums.CustomerErrorCodes;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.ErrorMessage;
import com.pizzify.shared.domain.validation.handler.Notification;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CepLookupController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("CepLookupController")
class CepLookupControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    CustomerAddressFacade customerAddressFacade;

    @Test
    @DisplayName("200 with the address data when the CEP is found")
    void givenFoundCep_whenGet_thenReturn200WithBody() throws Exception {
        when(customerAddressFacade.lookupByCep(any())).thenReturn(
            Result.success(new CepLookupResponse("01001000", "Praça da Sé", "Sé", "São Paulo", "SP")));

        mockMvc.perform(get("/api/v1/cep/01001000"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.cep").value("01001000"))
            .andExpect(jsonPath("$.city").value("São Paulo"))
            .andExpect(jsonPath("$.state").value("SP"));
    }

    @Test
    @DisplayName("422 when the CEP format is invalid")
    void givenInvalidFormat_whenGet_thenReturn422() throws Exception {
        Notification notification = Notification.create();
        notification.append(ErrorMessage.of(CustomerErrorCodes.ADDR_ZIP_INVALID, "CEP inválido.", "zipCode"));
        when(customerAddressFacade.lookupByCep(any())).thenReturn(Result.failure(CustomerRefusals.from(notification)));

        mockMvc.perform(get("/api/v1/cep/123"))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[0].field").value("zipCode"));
    }

    @Test
    @DisplayName("404 when the CEP is not found")
    void givenNotFoundCep_whenGet_thenReturn404() throws Exception {
        when(customerAddressFacade.lookupByCep(any())).thenReturn(Result.failure(CustomerRefusals.cepNotFound()));

        mockMvc.perform(get("/api/v1/cep/99999999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value(CustomerErrorCodes.CEP_NOT_FOUND.code()));
    }

    @Test
    @DisplayName("503 when the external source is unavailable")
    void givenUnavailableSource_whenGet_thenReturn503() throws Exception {
        when(customerAddressFacade.lookupByCep(any())).thenReturn(Result.failure(CustomerRefusals.cepLookupUnavailable()));

        mockMvc.perform(get("/api/v1/cep/01001000"))
            .andExpect(status().isServiceUnavailable())
            .andExpect(jsonPath("$.errors[0].code").value(CustomerErrorCodes.CEP_LOOKUP_UNAVAILABLE.code()));
    }
}
