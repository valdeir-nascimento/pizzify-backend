package com.pizzify.customer.integration;

import com.pizzify.support.AbstractIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.UUID;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("PUT /api/v1/customers/{id}")
class UpdateCustomerIT extends AbstractIntegrationTest {

    @Test
    @DisplayName("Updates an existing customer without touching addresses and returns 200")
    void givenExistingCustomer_whenUpdatingWithoutAddresses_thenReturnOkAndKeepAddresses() throws Exception {
        // given
        String id = createCustomerAndGetId("Maria Silva", "maria@exemplo.com");

        // when / then
        mockMvc.perform(put("/api/v1/customers/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(customerUpdatePayload("Maria Souza", "souza@exemplo.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Maria Souza"))
                .andExpect(jsonPath("$.email").value("souza@exemplo.com"))
                // FR-016/SC-006: a atualização do cadastro não recria nem remove endereços.
                .andExpect(jsonPath("$.addresses.length()").value(1))
                .andExpect(jsonPath("$.addresses[0].default").value(true));
    }

    @Test
    @DisplayName("Returns 404 when updating an unknown id")
    void givenUnknownId_whenUpdating_thenReturnNotFound() throws Exception {
        // given
        UUID unknownId = UUID.randomUUID();

        // when / then
        mockMvc.perform(put("/api/v1/customers/{id}", unknownId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(customerUpdatePayload("Maria Souza", "souza@exemplo.com")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errors[0].code").value("customer.not_found"));
    }

    @Test
    @DisplayName("Returns 409 when changing the email to one owned by another active customer")
    void givenEmailOfAnotherActiveCustomer_whenUpdating_thenReturnConflict() throws Exception {
        // given
        createCustomerAndGetId("Ana", "ana@exemplo.com");
        String brunoId = createCustomerAndGetId("Bruno", "bruno@exemplo.com");

        // when / then
        mockMvc.perform(put("/api/v1/customers/{id}", brunoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(customerUpdatePayload("Bruno", "ana@exemplo.com")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors[*].code", hasItem("customer.email.duplicated")));
    }
}
