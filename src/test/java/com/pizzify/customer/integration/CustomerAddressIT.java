package com.pizzify.customer.integration;

import com.pizzify.support.AbstractIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("/api/v1/customers/{customerId}/addresses")
class CustomerAddressIT extends AbstractIntegrationTest {

    private static final String ADDRESSES = "/api/v1/customers/{customerId}/addresses";
    private static final String ADDRESS = "/api/v1/customers/{customerId}/addresses/{addressId}";

    private String addressPayload(String street) {
        return """
            {
              "street": "%s",
              "number": "123",
              "district": "Centro",
              "city": "Sao Paulo",
              "state": "SP",
              "zipCode": "01001-000"
            }
            """.formatted(street);
    }

    private String addAddressAndGetId(String customerId, String street) throws Exception {
        String response = mockMvc.perform(post(ADDRESSES, customerId)
                .contentType(MediaType.APPLICATION_JSON).content(addressPayload(street)))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(response).get("id").asText();
    }

    private String firstAddressId(String customerId) throws Exception {
        String response = mockMvc.perform(get(ADDRESSES, customerId))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(response).get(0).get("id").asText();
    }

    // ---------- US1: adicionar ----------

    @Test
    @DisplayName("Adds an address and returns 201 with its own id")
    void givenActiveCustomer_whenAddingAddress_thenReturnCreatedWithId() throws Exception {
        // given
        String customerId = createCustomerAndGetId("Maria Silva", "maria@exemplo.com");

        // when / then
        mockMvc.perform(post(ADDRESSES, customerId).contentType(MediaType.APPLICATION_JSON).content(addressPayload("Rua Nova")))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.street").value("Rua Nova"))
            .andExpect(jsonPath("$.default").value(false));
    }

    @Test
    @DisplayName("Keeps exactly one default address after adding more")
    void givenCustomer_whenAddingSecondAddress_thenExactlyOneDefault() throws Exception {
        // given
        String customerId = createCustomerAndGetId("Maria Silva", "maria@exemplo.com");
        addAddressAndGetId(customerId, "Rua Nova");

        // when / then
        mockMvc.perform(get(ADDRESSES, customerId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(2)))
            .andExpect(jsonPath("$[?(@.default == true)]", hasSize(1)));
    }

    @Test
    @DisplayName("Returns 422 with all validation errors when the address is invalid")
    void givenInvalidAddress_whenAdding_thenReturnUnprocessableEntityWithAllErrors() throws Exception {
        // given
        String customerId = createCustomerAndGetId("Maria Silva", "maria@exemplo.com");
        String invalid = "{\"street\":\"\",\"number\":\"\",\"district\":\"\",\"city\":\"\",\"state\":\"SPX\",\"zipCode\":\"\"}";

        // when / then
        mockMvc.perform(post(ADDRESSES, customerId).contentType(MediaType.APPLICATION_JSON).content(invalid))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors.length()", greaterThanOrEqualTo(4)));
    }

    @Test
    @DisplayName("Returns 404 when adding an address to an unknown customer")
    void givenUnknownCustomer_whenAddingAddress_thenReturnNotFound() throws Exception {
        // when / then
        mockMvc.perform(post(ADDRESSES, UUID.randomUUID()).contentType(MediaType.APPLICATION_JSON).content(addressPayload("Rua Nova")))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.type").value("/problems/customer/not-found"));
    }

    @Test
    @DisplayName("Returns 409 when adding an address to an inactive customer")
    void givenInactiveCustomer_whenAddingAddress_thenReturnConflict() throws Exception {
        // given
        String customerId = createCustomerAndGetId("Maria Silva", "maria@exemplo.com");
        mockMvc.perform(delete("/api/v1/customers/{id}", customerId)).andExpect(status().isNoContent());

        // when / then
        mockMvc.perform(post(ADDRESSES, customerId).contentType(MediaType.APPLICATION_JSON).content(addressPayload("Rua Nova")))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.type").value("/problems/customer/inactive"));
    }

    // ---------- US2: listar e consultar ----------

    @Test
    @DisplayName("Gets an address by id and returns 404 for an unknown one")
    void givenCustomerWithAddress_whenFetchingById_thenReturnOkOrNotFound() throws Exception {
        // given
        String customerId = createCustomerAndGetId("Maria Silva", "maria@exemplo.com");
        String addressId = firstAddressId(customerId);

        // when / then
        mockMvc.perform(get(ADDRESS, customerId, addressId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(addressId))
            .andExpect(jsonPath("$.default").value(true));

        mockMvc.perform(get(ADDRESS, customerId, UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.type").value("/problems/address/not-found"));
    }

    // ---------- US3: atualizar preservando identidade ----------

    @Test
    @DisplayName("Updates an address keeping its id and leaving others untouched")
    void givenTwoAddresses_whenUpdatingOne_thenKeepIdAndOthers() throws Exception {
        // given
        String customerId = createCustomerAndGetId("Maria Silva", "maria@exemplo.com");
        String firstId = firstAddressId(customerId);
        String secondId = addAddressAndGetId(customerId, "Rua Outra");

        // when
        mockMvc.perform(put(ADDRESS, customerId, firstId)
                .contentType(MediaType.APPLICATION_JSON).content(addressPayload("Rua Editada")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(firstId))
            .andExpect(jsonPath("$.street").value("Rua Editada"));

        // then: the other address is unchanged
        mockMvc.perform(get(ADDRESS, customerId, secondId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.street").value("Rua Outra"));
    }

    @Test
    @DisplayName("Returns 404 when updating an address that does not belong to the customer")
    void givenUnknownAddress_whenUpdating_thenReturnNotFound() throws Exception {
        // given
        String customerId = createCustomerAndGetId("Maria Silva", "maria@exemplo.com");

        // when / then
        mockMvc.perform(put(ADDRESS, customerId, UUID.randomUUID())
                .contentType(MediaType.APPLICATION_JSON).content(addressPayload("Rua X")))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.type").value("/problems/address/not-found"));
    }

    // ---------- US4: remover mantendo >= 1 ----------

    @Test
    @DisplayName("Removes a non-default address and returns 204 when another remains")
    void givenTwoAddresses_whenRemovingOne_thenReturnNoContent() throws Exception {
        // given
        String customerId = createCustomerAndGetId("Maria Silva", "maria@exemplo.com");
        String secondId = addAddressAndGetId(customerId, "Rua Outra");

        // when / then
        mockMvc.perform(delete(ADDRESS, customerId, secondId)).andExpect(status().isNoContent());
        mockMvc.perform(get(ADDRESSES, customerId)).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    @DisplayName("Returns 409 when removing the only remaining address")
    void givenSingleAddress_whenRemovingIt_thenReturnConflict() throws Exception {
        // given
        String customerId = createCustomerAndGetId("Maria Silva", "maria@exemplo.com");
        String onlyId = firstAddressId(customerId);

        // when / then
        mockMvc.perform(delete(ADDRESS, customerId, onlyId))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.type").value("/problems/address/last-remaining"));
    }

    @Test
    @DisplayName("Promotes another address to default when the default is removed")
    void givenDefaultAmongMany_whenRemovingDefault_thenAnotherBecomesDefault() throws Exception {
        // given
        String customerId = createCustomerAndGetId("Maria Silva", "maria@exemplo.com");
        String defaultId = firstAddressId(customerId);
        String secondId = addAddressAndGetId(customerId, "Rua Outra");

        // when
        mockMvc.perform(delete(ADDRESS, customerId, defaultId)).andExpect(status().isNoContent());

        // then
        mockMvc.perform(get(ADDRESS, customerId, secondId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.default").value(true));
    }

    // ---------- US5: definir padrao ----------

    @Test
    @DisplayName("Sets an address as the single default and is idempotent")
    void givenTwoAddresses_whenSettingDefault_thenItBecomesTheOnlyDefault() throws Exception {
        // given
        String customerId = createCustomerAndGetId("Maria Silva", "maria@exemplo.com");
        String firstId = firstAddressId(customerId);
        String secondId = addAddressAndGetId(customerId, "Rua Outra");

        // when: set the second as default
        mockMvc.perform(put(ADDRESS + "/default", customerId, secondId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(secondId))
            .andExpect(jsonPath("$.default").value(true));

        // then: exactly one default, and it is the second; setting it again is idempotent
        mockMvc.perform(get(ADDRESS, customerId, firstId)).andExpect(jsonPath("$.default").value(false));
        mockMvc.perform(put(ADDRESS + "/default", customerId, secondId)).andExpect(status().isOk());
        mockMvc.perform(get(ADDRESSES, customerId)).andExpect(jsonPath("$[?(@.default == true)]", hasSize(1)));
    }

    @Test
    @DisplayName("Moves the default back to an earlier address keeping a single default")
    void givenDefaultOnSecond_whenMovingItBackToFirst_thenSucceedsWithSingleDefault() throws Exception {
        // given
        String customerId = createCustomerAndGetId("Maria Silva", "maria@exemplo.com");
        String firstId = firstAddressId(customerId);              // A (padrão inicial)
        String secondId = addAddressAndGetId(customerId, "Rua Outra"); // B

        // when: A -> B (seguro) e depois B -> A (ordem perigosa p/ índice único parcial por linha)
        mockMvc.perform(put(ADDRESS + "/default", customerId, secondId)).andExpect(status().isOk());
        mockMvc.perform(put(ADDRESS + "/default", customerId, firstId)).andExpect(status().isOk());

        // then
        mockMvc.perform(get(ADDRESS, customerId, firstId)).andExpect(jsonPath("$.default").value(true));
        mockMvc.perform(get(ADDRESSES, customerId)).andExpect(jsonPath("$[?(@.default == true)]", hasSize(1)));
    }

    @Test
    @DisplayName("Returns 404 when setting as default an unknown address")
    void givenUnknownAddress_whenSettingDefault_thenReturnNotFound() throws Exception {
        // given
        String customerId = createCustomerAndGetId("Maria Silva", "maria@exemplo.com");

        // when / then
        mockMvc.perform(put(ADDRESS + "/default", customerId, UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.type").value("/problems/address/not-found"));
    }
}
