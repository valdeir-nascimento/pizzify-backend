package com.pizzify.support;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.containers.PostgreSQLContainer;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Base dos testes de integração: roda contra um PostgreSQL real e executa cada
 * teste em uma transação revertida ao final, garantindo isolamento.
 *
 * <p>Por padrão, sobe o banco via Testcontainers (ideal para CI). Em ambientes
 * onde o runtime de testes não consegue falar com o Docker (ex.: Docker Desktop
 * via named pipe no Windows), informe um banco externo já em execução passando
 * {@code -Dit.db.url=jdbc:postgresql://host:porta/base} (e, opcionalmente,
 * {@code it.db.username}/{@code it.db.password}); nesse caso o container não é
 * iniciado.
 */
@SpringBootTest
@Transactional
public abstract class AbstractIntegrationTest {

    private static final String EXTERNAL_URL = blankToNull(System.getProperty("it.db.url"));
    private static final String EXTERNAL_USER = System.getProperty("it.db.username", "pizzify");
    private static final String EXTERNAL_PASSWORD = System.getProperty("it.db.password", "pizzify");

    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }

    static final PostgreSQLContainer<?> POSTGRES;

    static {
        if (EXTERNAL_URL == null) {
            POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");
            POSTGRES.start();
        } else {
            POSTGRES = null;
        }
    }

    @DynamicPropertySource
    static void datasourceProperties(DynamicPropertyRegistry registry) {
        if (EXTERNAL_URL != null) {
            registry.add("spring.datasource.url", () -> EXTERNAL_URL);
            registry.add("spring.datasource.username", () -> EXTERNAL_USER);
            registry.add("spring.datasource.password", () -> EXTERNAL_PASSWORD);
        } else {
            registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
            registry.add("spring.datasource.username", POSTGRES::getUsername);
            registry.add("spring.datasource.password", POSTGRES::getPassword);
        }
    }

    @Autowired
    private WebApplicationContext webApplicationContext;

    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected JdbcTemplate jdbcTemplate;

    /**
     * Esvazia todas as tabelas de aplicação (menos o histórico do Flyway). Usado pelos poucos ITs que rodam
     * <b>sem</b> a transação de teste (ex.: os que verificam o avanço cross-context disparado por
     * {@code @TransactionalEventListener(AFTER_COMMIT)}, que só dispara com commit real) para limpar os
     * dados commitados ao final, preservando o isolamento dos demais.
     */
    protected void cleanDatabase() {
        final List<String> tables = jdbcTemplate.queryForList(
            "SELECT tablename FROM pg_tables WHERE schemaname = 'public' AND tablename <> 'flyway_schema_history'",
            String.class);
        if (tables.isEmpty()) {
            return;
        }
        final String joined = tables.stream().map(t -> "\"" + t + "\"").reduce((a, b) -> a + ", " + b).orElseThrow();
        jdbcTemplate.execute("TRUNCATE TABLE " + joined + " RESTART IDENTITY CASCADE");
    }

    /**
     * Com a camada de segurança (013) no classpath, toda requisição passa pela {@code SecurityFilterChain}.
     * O MockMvc é montado com {@code springSecurity()} e, por padrão, autentica como ADMIN — assim os ITs
     * dos contextos 001–012 (escritos antes da autorização) continuam exercitando os endpoints sem alteração.
     * ITs que validam autorização por papel sobrepõem o padrão por requisição com {@link #asRoles(String...)}.
     */
    @BeforeEach
    void setUpMockMvc() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
            .apply(springSecurity())
            .defaultRequest(get("/").with(asRoles("ADMIN")))
            .build();
    }

    /**
     * Pós-processador que autentica a requisição com os papéis informados (sem o prefixo {@code ROLE_}),
     * injetando um JWT de teste. Sobrepõe o ADMIN padrão quando aplicado diretamente na requisição.
     */
    protected static RequestPostProcessor asRoles(final String... roles) {
        final SimpleGrantedAuthority[] authorities = Arrays.stream(roles)
            .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
            .toArray(SimpleGrantedAuthority[]::new);
        return jwt().authorities(authorities);
    }

    /**
     * Monta o corpo JSON de cadastro/atualização com um endereço válido.
     */
    protected String customerPayload(String name, String email) {
        return """
            {
              "name": "%s",
              "email": "%s",
              "phone": "+55 11 98888-7777",
              "addresses": [
                {
                  "street": "Rua das Flores",
                  "number": "123",
                  "district": "Centro",
                  "city": "Sao Paulo",
                  "state": "SP",
                  "zipCode": "01001-000"
                }
              ]
            }
            """.formatted(name, email);
    }

    /**
     * Monta o corpo JSON da atualização do cadastro do cliente — sem {@code addresses} (FR-016): a
     * gestão de endereços deixou de ocorrer no PUT do cliente.
     */
    protected String customerUpdatePayload(String name, String email) {
        return """
            {
              "name": "%s",
              "email": "%s",
              "phone": "+55 11 97777-6666"
            }
            """.formatted(name, email);
    }

    /**
     * Cadastra um cliente e devolve o identificador gerado.
     */
    protected String createCustomerAndGetId(String name, String email) throws Exception {
        String response = mockMvc.perform(post("/api/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(customerPayload(name, email)))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString(StandardCharsets.UTF_8);
        return objectMapper.readTree(response).get("id").asText();
    }
}
