package com.pizzify.identity.presentation;

import com.pizzify.identity.application.common.AccountResponse;
import com.pizzify.identity.application.common.IdentityRefusals;
import com.pizzify.identity.application.facade.IdentityFacade;
import com.pizzify.identity.domain.enums.IdentityErrorCodes;
import com.pizzify.identity.presentation.account.AccountController;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.ErrorCode;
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

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccountController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("AccountController")
class AccountControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    IdentityFacade identityFacade;

    private Notification notificationWith(ErrorCode code, String message, String field) {
        Notification notification = Notification.create();
        notification.append(ErrorMessage.of(code, message, field));
        return notification;
    }

    private AccountResponse manager(String login) {
        return new AccountResponse(UUID.randomUUID(), login, List.of("MANAGER"), "ACTIVE", Instant.now(), Instant.now());
    }

    private String provisionBody(String login, String password, String role) {
        return "{\"loginIdentifier\":\"%s\",\"password\":\"%s\",\"roles\":[\"%s\"]}".formatted(login, password, role);
    }

    // ----- provision ----------------------------------------------------------------------------

    @Test
    @DisplayName("POST /accounts -> 201 (no password in the body)")
    void givenValid_whenProvisioning_thenCreated() throws Exception {
        when(identityFacade.provision(any())).thenReturn(Result.success(manager("boss@pizzify.com")));

        mockMvc.perform(post("/api/v1/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(provisionBody("boss@pizzify.com", "secret123", "MANAGER")))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.roles[0]").value("MANAGER"))
            .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    @DisplayName("POST /accounts -> 409 when the login is taken")
    void givenDuplicate_whenProvisioning_thenConflict() throws Exception {
        when(identityFacade.provision(any())).thenReturn(Result.failure(IdentityRefusals.from(
            notificationWith(IdentityErrorCodes.LOGIN_IDENTIFIER_DUPLICATE, "Já existe.", "loginIdentifier"))));

        mockMvc.perform(post("/api/v1/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(provisionBody("dup@pizzify.com", "secret123", "MANAGER")))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[0].code").value(IdentityErrorCodes.LOGIN_IDENTIFIER_DUPLICATE.code()));
    }

    @Test
    @DisplayName("POST /accounts -> 422 for an invalid role")
    void givenInvalidRole_whenProvisioning_thenUnprocessable() throws Exception {
        when(identityFacade.provision(any())).thenReturn(Result.failure(IdentityRefusals.from(
            notificationWith(IdentityErrorCodes.ROLE_INVALID, "Papel inválido.", "roles"))));

        mockMvc.perform(post("/api/v1/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(provisionBody("boss@pizzify.com", "secret123", "WIZARD")))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[0].field").value("roles"));
    }

    // ----- get / list ---------------------------------------------------------------------------

    @Test
    @DisplayName("GET /accounts/{id} -> 200 without a password")
    void givenExisting_whenGetting_thenOk() throws Exception {
        when(identityFacade.getById(any())).thenReturn(Result.success(manager("boss@pizzify.com")));

        mockMvc.perform(get("/api/v1/accounts/{id}", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.loginIdentifier").value("boss@pizzify.com"))
            .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    @DisplayName("GET /accounts/{id} -> 404 when missing")
    void givenMissing_whenGetting_thenNotFound() throws Exception {
        when(identityFacade.getById(any())).thenReturn(Result.failure(IdentityRefusals.accountNotFound()));

        mockMvc.perform(get("/api/v1/accounts/{id}", UUID.randomUUID()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.errors[0].code").value(IdentityErrorCodes.ACCOUNT_NOT_FOUND.code()));
    }

    @Test
    @DisplayName("GET /accounts -> 200 with a page of accounts")
    void givenAccounts_whenListing_thenPage() throws Exception {
        when(identityFacade.list(any())).thenReturn(Result.success(
            PageResult.of(List.of(manager("a@pizzify.com"), manager("b@pizzify.com")), 0, 20, 2)));

        mockMvc.perform(get("/api/v1/accounts").param("role", "MANAGER").param("status", "ACTIVE"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray())
            .andExpect(jsonPath("$.totalElements").value(2));
    }

    // ----- deactivate / reactivate --------------------------------------------------------------

    @Test
    @DisplayName("POST /accounts/{id}/deactivate -> 200 (status INACTIVE)")
    void givenActive_whenDeactivating_thenOk() throws Exception {
        AccountResponse inactive = new AccountResponse(
            UUID.randomUUID(), "boss@pizzify.com", List.of("MANAGER"), "INACTIVE", Instant.now(), Instant.now());
        when(identityFacade.deactivate(any())).thenReturn(Result.success(inactive));

        mockMvc.perform(post("/api/v1/accounts/{id}/deactivate", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("INACTIVE"));
    }

    @Test
    @DisplayName("POST /accounts/{id}/deactivate -> 404 when missing")
    void givenMissing_whenDeactivating_thenNotFound() throws Exception {
        when(identityFacade.deactivate(any())).thenReturn(Result.failure(IdentityRefusals.accountNotFound()));

        mockMvc.perform(post("/api/v1/accounts/{id}/deactivate", UUID.randomUUID()))
            .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /accounts/{id}/reactivate -> 200 (status ACTIVE)")
    void givenInactive_whenReactivating_thenOk() throws Exception {
        when(identityFacade.reactivate(any())).thenReturn(Result.success(manager("boss@pizzify.com")));

        mockMvc.perform(post("/api/v1/accounts/{id}/reactivate", UUID.randomUUID()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    @DisplayName("POST /accounts/{id}/reactivate -> 422 on invalid transition")
    void givenActive_whenReactivating_thenUnprocessable() throws Exception {
        when(identityFacade.reactivate(any())).thenReturn(Result.failure(IdentityRefusals.from(
            notificationWith(IdentityErrorCodes.ACCOUNT_STATUS_INVALID_TRANSITION, "A conta já está ativa.", null))));

        mockMvc.perform(post("/api/v1/accounts/{id}/reactivate", UUID.randomUUID()))
            .andExpect(status().isUnprocessableEntity());
    }
}
