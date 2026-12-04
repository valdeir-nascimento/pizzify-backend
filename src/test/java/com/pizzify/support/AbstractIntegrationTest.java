package com.pizzify.support;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;

import java.nio.charset.StandardCharsets;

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
@AutoConfigureMockMvc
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
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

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
