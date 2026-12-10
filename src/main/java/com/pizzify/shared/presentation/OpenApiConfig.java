package com.pizzify.shared.presentation;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * Metadados globais da documentação OpenAPI e o esquema de segurança Bearer (JWT) referenciado
 * pelas interfaces {@code *ControllerOpenApi} via {@code @SecurityRequirement(name = "bearer-jwt")}.
 */
@Configuration
@OpenAPIDefinition(info = @Info(
    title = "Pizzify API",
    version = "v1",
    description = "API do Pizzify — pizzaria: clientes, cardápio, pedidos, cozinha, entrega, "
        + "pagamentos, cupons, estoque e notificações. Erros no formato ProblemDetail "
        + "(application/problem+json)."))
@SecurityScheme(
    name = "bearer-jwt",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT",
    description = "Token JWT obtido em POST /api/v1/auth/login (enviar como: Authorization: Bearer <token>).")
public class OpenApiConfig {
}
