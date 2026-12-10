package com.pizzify.identity.presentation.auth.openapi;

import com.pizzify.identity.presentation.auth.request.LoginRequest;
import com.pizzify.identity.presentation.auth.request.RegisterCustomerRequest;
import com.pizzify.shared.presentation.OpenApiExamples;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

/**
 * Documentação OpenAPI do {@code AuthController} (Princípio III: doc isolada do controller).
 * As anotações Swagger vivem aqui; o controller apenas implementa a interface e mantém os
 * mapeamentos Spring MVC. Textos em português; nomes técnicos em inglês (Princípio V).
 *
 * <p>Ambas as operações são públicas ({@code permitAll}): não há {@link io.swagger.v3.oas.annotations.security.SecurityRequirement},
 * nem 403, nem um 401 de "não autenticado" — o 401 do login é específico de credenciais inválidas.
 */
@Tag(name = "Autenticação", description = "Autorregistro de cliente e autenticação (emissão de token). Público.")
public interface AuthControllerOpenApi {

    @Operation(summary = "Autorregistra um cliente",
        description = "Cria uma conta de cliente (papel CUSTOMER, situação ACTIVE) a partir de um "
            + "identificador de login e senha. A senha nunca é devolvida.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Conta de cliente criada.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Registrada", value = AuthOpenApiExamples.SUCCESS_REGISTER))),
        @ApiResponse(responseCode = "422", description = "Dados inválidos (campo obrigatório ausente ou senha fraca).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Validação", value = AuthOpenApiExamples.PROBLEM_REGISTER_VALIDATION))),
        @ApiResponse(responseCode = "409", description = "Identificador de login/e-mail já utilizado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Login em uso", value = AuthOpenApiExamples.PROBLEM_LOGIN_DUPLICATE)))
    })
    ResponseEntity<Object> register(RegisterCustomerRequest request);

    @Operation(summary = "Autentica e emite um token",
        description = "Valida as credenciais e devolve um token de acesso (Bearer) com validade e papéis.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Autenticado; token emitido.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Token", value = AuthOpenApiExamples.SUCCESS_LOGIN))),
        @ApiResponse(responseCode = "401", description = "Credenciais inválidas (login desconhecido, senha errada ou conta inativa).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Credenciais inválidas", value = AuthOpenApiExamples.PROBLEM_CREDENTIALS_INVALID))),
        @ApiResponse(responseCode = "422", description = "Dados inválidos (campo obrigatório ausente).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Validação", value = AuthOpenApiExamples.PROBLEM_VALIDATION)))
    })
    ResponseEntity<Object> login(LoginRequest request);
}
