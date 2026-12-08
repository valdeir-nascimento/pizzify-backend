package com.pizzify.identity.presentation;

import com.pizzify.identity.application.common.AccountResponse;
import com.pizzify.identity.application.common.AuthenticationResponse;
import com.pizzify.identity.application.common.IdentityRefusals;
import com.pizzify.identity.application.facade.IdentityFacade;
import com.pizzify.identity.domain.enums.IdentityErrorCodes;
import com.pizzify.identity.presentation.auth.AuthController;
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
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("AuthController")
class AuthControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    IdentityFacade identityFacade;

    private Notification notificationWith(ErrorCode code, String message, String field) {
        Notification notification = Notification.create();
        notification.append(ErrorMessage.of(code, message, field));
        return notification;
    }

    private String body(String login, String password) {
        return "{\"loginIdentifier\":\"%s\",\"password\":\"%s\"}".formatted(login, password);
    }

    // ----- register -----------------------------------------------------------------------------

    @Test
    @DisplayName("POST /auth/register -> 201 without the password, status ACTIVE, roles [CUSTOMER]")
    void givenValid_whenRegistering_thenCreated() throws Exception {
        AccountResponse response = new AccountResponse(
            UUID.randomUUID(), "new@pizzify.com", List.of("CUSTOMER"), "ACTIVE", Instant.now(), Instant.now());
        when(identityFacade.register(any())).thenReturn(Result.success(response));

        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body("new@pizzify.com", "secret123")))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("ACTIVE"))
            .andExpect(jsonPath("$.roles[0]").value("CUSTOMER"))
            .andExpect(jsonPath("$.loginIdentifier").value("new@pizzify.com"))
            .andExpect(jsonPath("$.password").doesNotExist())
            .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    @DisplayName("POST /auth/register -> 409 when the login is already taken")
    void givenDuplicate_whenRegistering_thenConflict() throws Exception {
        when(identityFacade.register(any())).thenReturn(Result.failure(IdentityRefusals.from(
            notificationWith(IdentityErrorCodes.LOGIN_IDENTIFIER_DUPLICATE, "Já existe.", "loginIdentifier"))));

        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body("dup@pizzify.com", "secret123")))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.errors[0].code").value(IdentityErrorCodes.LOGIN_IDENTIFIER_DUPLICATE.code()));
    }

    @Test
    @DisplayName("POST /auth/register -> 422 when the password is weak")
    void givenWeakPassword_whenRegistering_thenUnprocessable() throws Exception {
        when(identityFacade.register(any())).thenReturn(Result.failure(IdentityRefusals.from(
            notificationWith(IdentityErrorCodes.PASSWORD_WEAK, "Senha fraca.", "password"))));

        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body("new@pizzify.com", "short")))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors[0].field").value("password"));
    }

    // ----- login --------------------------------------------------------------------------------

    @Test
    @DisplayName("POST /auth/login -> 200 with accessToken/tokenType/expiresAt/roles")
    void givenValid_whenLogin_thenOk() throws Exception {
        AuthenticationResponse response = new AuthenticationResponse(
            "the-token", "Bearer", Instant.now().plus(1, ChronoUnit.HOURS), List.of("CUSTOMER"));
        when(identityFacade.authenticate(any())).thenReturn(Result.success(response));

        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body("ok@pizzify.com", "secret123")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.accessToken").value("the-token"))
            .andExpect(jsonPath("$.tokenType").value("Bearer"))
            .andExpect(jsonPath("$.expiresAt").exists())
            .andExpect(jsonPath("$.roles[0]").value("CUSTOMER"));
    }

    @Test
    @DisplayName("POST /auth/login -> 401 generic for bad/unknown/inactive credentials")
    void givenInvalid_whenLogin_thenUnauthorized() throws Exception {
        when(identityFacade.authenticate(any())).thenReturn(Result.failure(IdentityRefusals.invalidCredentials()));

        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body("ghost@pizzify.com", "whatever1")))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.errors[0].code").value(IdentityErrorCodes.CREDENTIALS_INVALID.code()));
    }
}
