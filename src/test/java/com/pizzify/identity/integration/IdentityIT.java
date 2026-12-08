package com.pizzify.identity.integration;

import com.pizzify.identity.domain.enums.Role;
import com.pizzify.identity.domain.gateway.SessionTokenIssuer;
import com.pizzify.identity.domain.valueobject.AuthenticatedPrincipal;
import com.pizzify.identity.domain.valueobject.SessionToken;
import com.pizzify.support.AbstractIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.context.WebApplicationContext;

import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

/**
 * IT ponta a ponta do {@code identity} (013) contra Postgres real (migração V13): auto-registro → login
 * (token real) → acesso autorizado e negado por papel → ADMIN provisiona gerente → desativa a conta →
 * novo login falha (401). Login inexistente/errado → 401 genérico. Usa a segurança real (sem o ADMIN
 * padrão do harness); o token de ADMIN para as rotas de gestão é emitido pelo {@link SessionTokenIssuer}.
 */
@DisplayName("Identity end-to-end IT")
class IdentityIT extends AbstractIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private SessionTokenIssuer tokenIssuer;

    @BeforeEach
    void rebuildWithoutDefaultAdmin() {
        this.mockMvc = webAppContextSetup(context).apply(springSecurity()).build();
    }

    private String adminBearer() {
        SessionToken token = tokenIssuer.issue(AuthenticatedPrincipal.of(
            UUID.randomUUID(), "admin@pizzify.com", Set.of(Role.ADMIN)));
        return "Bearer " + token.value();
    }

    private String loginBody(final String login, final String password) {
        return "{\"loginIdentifier\":\"%s\",\"password\":\"%s\"}".formatted(login, password);
    }

    @Test
    @DisplayName("register -> login -> authorized/denied by role -> provision -> deactivate -> login fails")
    void fullLifecycle() throws Exception {
        String login = "customer-%s@pizzify.com".formatted(UUID.randomUUID());
        String password = "secret123";

        // 1) Auto-registro (público): 201, nasce CUSTOMER/ACTIVE, sem senha no corpo.
        String registerResponse = mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginBody(login, password)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.roles[0]").value("CUSTOMER"))
            .andExpect(jsonPath("$.status").value("ACTIVE"))
            .andExpect(jsonPath("$.password").doesNotExist())
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        String accountId = objectMapper.readTree(registerResponse).get("id").asText();

        // 2) Login (público): 200 com token real.
        String loginResponse = mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginBody(login, password)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.accessToken").isNotEmpty())
            .andExpect(jsonPath("$.tokenType").value("Bearer"))
            .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        String customerToken = "Bearer " + objectMapper.readTree(loginResponse).get("accessToken").asText();

        // 3) Acesso autorizado com o token do cliente (catálogo) → passa pela segurança.
        MvcResult catalog = mockMvc.perform(get("/api/v1/products").header(HttpHeaders.AUTHORIZATION, customerToken))
            .andReturn();
        assertThat(catalog.getResponse().getStatus()).isNotIn(401, 403);

        // 4) Negado por papel: cliente em relatórios → 403.
        mockMvc.perform(get("/api/v1/reports/sales").header(HttpHeaders.AUTHORIZATION, customerToken))
            .andExpect(status().isForbidden());

        // 5) ADMIN provisiona um gerente → 201.
        String managerLogin = "manager-%s@pizzify.com".formatted(UUID.randomUUID());
        mockMvc.perform(post("/api/v1/accounts")
                .header(HttpHeaders.AUTHORIZATION, adminBearer())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"loginIdentifier\":\"%s\",\"password\":\"secret123\",\"roles\":[\"MANAGER\"]}"
                    .formatted(managerLogin)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.roles[0]").value("MANAGER"));

        // 6) ADMIN desativa a conta do cliente → 200, status INACTIVE.
        mockMvc.perform(post("/api/v1/accounts/{id}/deactivate", accountId)
                .header(HttpHeaders.AUTHORIZATION, adminBearer()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("INACTIVE"));

        // 7) Novo login do cliente desativado → 401 genérico.
        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginBody(login, password)))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.errors[0].code").value("identity.credentials.invalid"));
    }

    @Test
    @DisplayName("unknown / wrong login -> 401 generic")
    void unknownLogin() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginBody("ghost-%s@pizzify.com".formatted(UUID.randomUUID()), "whatever1")))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.errors[0].code").value("identity.credentials.invalid"));
    }
}
