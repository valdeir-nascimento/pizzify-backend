package com.pizzify.customer.integration;

import com.pizzify.support.AbstractIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("POST /api/v1/customers")
class CreateCustomerIT extends AbstractIntegrationTest {

    @Test
    @DisplayName("Creates a customer and returns 201 with an active status")
    void givenValidPayload_whenCreatingCustomer_thenReturnCreated() throws Exception {
        // given
        String payload = customerPayload("Maria Silva", "maria@exemplo.com");

        // when / then
        mockMvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON).content(payload))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.status").value("ACTIVE"))
            .andExpect(jsonPath("$.addresses.length()").value(1));
    }

    @Test
    @DisplayName("Rejects a duplicated email (case-insensitive) with 409")
    void givenAlreadyRegisteredEmailIgnoringCase_whenCreatingCustomer_thenReturnConflict() throws Exception {
        // given
        createCustomerAndGetId("Maria Silva", "maria@exemplo.com");

        // when / then
        mockMvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON)
                .content(customerPayload("Outra Maria", "MARIA@Exemplo.COM")))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[*].code", hasItem("customer.email.duplicated")));
    }

    @Test
    @DisplayName("Returns 422 with all validation errors at once")
    void givenMultipleInvalidFields_whenCreatingCustomer_thenReturnUnprocessableEntityWithAllErrors() throws Exception {
        // given
        String invalid = "{\"name\":\"\",\"email\":\"invalido\",\"phone\":\"x\",\"addresses\":[]}";

        // when / then
        mockMvc.perform(post("/api/v1/customers").contentType(MediaType.APPLICATION_JSON).content(invalid))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors.length()", greaterThanOrEqualTo(4)));
    }
}
