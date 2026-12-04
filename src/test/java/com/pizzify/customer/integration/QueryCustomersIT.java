package com.pizzify.customer.integration;

import com.pizzify.support.AbstractIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("GET /api/v1/customers")
class QueryCustomersIT extends AbstractIntegrationTest {

    @Test
    @DisplayName("Returns 200 with the customer when fetching an existing id")
    void givenExistingCustomerId_whenFetchingById_thenReturnOk() throws Exception {
        // given
        String id = createCustomerAndGetId("Maria Silva", "maria@exemplo.com");

        // when / then
        mockMvc.perform(get("/api/v1/customers/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    @DisplayName("Returns 404 when the id does not match any customer")
    void givenUnknownId_whenFetchingById_thenReturnNotFound() throws Exception {
        // given
        UUID unknownId = UUID.randomUUID();

        // when / then
        mockMvc.perform(get("/api/v1/customers/{id}", unknownId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errors[0].code").value("customer.not_found"));
    }

    @Test
    @DisplayName("Lists only active customers, excluding deactivated ones")
    void givenActiveAndInactiveCustomers_whenListing_thenReturnOnlyActive() throws Exception {
        // given
        createCustomerAndGetId("Ana Ativa", "ana@exemplo.com");
        String inactiveId = createCustomerAndGetId("Bruno Inativo", "bruno@exemplo.com");
        mockMvc.perform(delete("/api/v1/customers/{id}", inactiveId)).andExpect(status().isNoContent());

        // when / then
        mockMvc.perform(get("/api/v1/customers").param("page", "0").param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].email").value("ana@exemplo.com"));
    }
}
