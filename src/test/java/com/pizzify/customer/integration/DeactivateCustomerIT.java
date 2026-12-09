package com.pizzify.customer.integration;

import com.pizzify.support.AbstractIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("DELETE /api/v1/customers/{id}")
class DeactivateCustomerIT extends AbstractIntegrationTest {

    @Test
    @DisplayName("Deactivates an active customer and returns 204")
    void givenActiveCustomer_whenDeactivating_thenReturnNoContent() throws Exception {
        // given
        String id = createCustomerAndGetId("Maria Silva", "maria@exemplo.com");

        // when / then
        mockMvc.perform(delete("/api/v1/customers/{id}", id))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Returns 409 when deactivating a customer that is already inactive")
    void givenAlreadyInactiveCustomer_whenDeactivating_thenReturnConflict() throws Exception {
        // given
        String id = createCustomerAndGetId("Maria Silva", "maria@exemplo.com");
        mockMvc.perform(delete("/api/v1/customers/{id}", id)).andExpect(status().isNoContent());

        // when / then
        mockMvc.perform(delete("/api/v1/customers/{id}", id))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value("/problems/customer/already-inactive"));
    }

    @Test
    @DisplayName("Returns 404 when deactivating an unknown id")
    void givenUnknownId_whenDeactivating_thenReturnNotFound() throws Exception {
        // given
        UUID unknownId = UUID.randomUUID();

        // when / then
        mockMvc.perform(delete("/api/v1/customers/{id}", unknownId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("/problems/customer/not-found"));
    }
}
