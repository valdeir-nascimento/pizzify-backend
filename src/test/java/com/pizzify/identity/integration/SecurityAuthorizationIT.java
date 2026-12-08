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
 * Prova da camada transversal de autorização (US3): exercita a {@code SecurityFilterChain} real com
 * <b>tokens de verdade</b> emitidos por papel (sem o jwt() mock do harness) contra ao menos um endpoint de
 * cada faixa da matriz — sem credencial → 401, papel insuficiente → 403, papel autorizado → passa, públicos
 * livres, token adulterado → 401. Confirma que os contextos 001–012 continuam intocados (SC-005/SC-006/SC-007).
 */
@DisplayName("Security authorization (matrix) IT")
class SecurityAuthorizationIT extends AbstractIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private SessionTokenIssuer tokenIssuer;

    /**
     * Reconstrói o MockMvc com a segurança real, mas <b>sem</b> o ADMIN padrão do harness: aqui cada
     * requisição leva (ou não) um {@code Authorization: Bearer} de verdade, para validar a cadeia de ponta a ponta.
     */
    @BeforeEach
    void rebuildWithoutDefaultAdmin() {
        this.mockMvc = webAppContextSetup(context).apply(springSecurity()).build();
    }

    private String bearer(final Role... roles) {
        SessionToken token = tokenIssuer.issue(AuthenticatedPrincipal.of(
            UUID.randomUUID(), "principal@pizzify.com", Set.of(roles)));
        return "Bearer " + token.value();
    }

    @Test
    @DisplayName("protected endpoint without a token -> 401 authentication_required")
    void givenNoToken_whenProtected_then401() throws Exception {
        mockMvc.perform(get("/api/v1/reports/sales"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.errors[0].code").value("authentication_required"));
    }

    @Test
    @DisplayName("insufficient role -> 403 access_denied (CUSTOMER on reports)")
    void givenInsufficientRole_whenProtected_then403() throws Exception {
        mockMvc.perform(get("/api/v1/reports/sales").header(HttpHeaders.AUTHORIZATION, bearer(Role.CUSTOMER)))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.errors[0].code").value("access_denied"));
    }

    @Test
    @DisplayName("authorized role passes security (MANAGER on reports) -> not 401/403")
    void givenAuthorizedRole_whenProtected_thenPassesSecurity() throws Exception {
        MvcResult result = mockMvc.perform(
                get("/api/v1/reports/sales").header(HttpHeaders.AUTHORIZATION, bearer(Role.MANAGER)))
            .andReturn();

        assertThat(result.getResponse().getStatus()).isNotIn(401, 403);
    }

    @Test
    @DisplayName("CUSTOMER can read the catalog (GET /products) -> not 401/403")
    void givenCustomer_whenReadingCatalog_thenAuthorized() throws Exception {
        MvcResult result = mockMvc.perform(
                get("/api/v1/products").header(HttpHeaders.AUTHORIZATION, bearer(Role.CUSTOMER)))
            .andReturn();

        assertThat(result.getResponse().getStatus()).isNotIn(401, 403);
    }

    @Test
    @DisplayName("public register is reachable without a token -> 201")
    void givenNoToken_whenRegistering_thenPublic() throws Exception {
        String body = "{\"loginIdentifier\":\"public-%s@pizzify.com\",\"password\":\"secret123\"}"
            .formatted(UUID.randomUUID());

        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("/accounts/** requires ADMIN -> 403 for a non-ADMIN token")
    void givenNonAdmin_whenAccounts_then403() throws Exception {
        mockMvc.perform(get("/api/v1/accounts").header(HttpHeaders.AUTHORIZATION, bearer(Role.MANAGER)))
            .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("/accounts/** with an ADMIN token -> passes security (not 401/403)")
    void givenAdmin_whenAccounts_thenPassesSecurity() throws Exception {
        MvcResult result = mockMvc.perform(
                get("/api/v1/accounts").header(HttpHeaders.AUTHORIZATION, bearer(Role.ADMIN)))
            .andReturn();

        assertThat(result.getResponse().getStatus()).isNotIn(401, 403);
    }

    @Test
    @DisplayName("tampered token -> 401")
    void givenTamperedToken_whenProtected_then401() throws Exception {
        String valid = bearer(Role.MANAGER);
        String tampered = valid.substring(0, valid.length() - 2)
            + (valid.endsWith("a") ? "bb" : "aa");

        mockMvc.perform(get("/api/v1/reports/sales").header(HttpHeaders.AUTHORIZATION, tampered))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("garbage token -> 401")
    void givenGarbageToken_whenProtected_then401() throws Exception {
        mockMvc.perform(get("/api/v1/reports/sales").header(HttpHeaders.AUTHORIZATION, "Bearer not-a-jwt"))
            .andExpect(status().isUnauthorized());
    }
}
