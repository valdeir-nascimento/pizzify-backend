package com.pizzify.identity.presentation.auth.openapi;

/**
 * Exemplos (JSON) da documentacao OpenAPI de {@code AuthController}.
 *
 * <p>Nomes de campos em ingles; textos ao usuario em portugues. Mantidos como constantes
 * para reuso em {@code @ExampleObject} (Principio IV/V da auditoria REST).</p>
 */
final class AuthOpenApiExamples {

    private AuthOpenApiExamples() {
    }

    static final String SUCCESS_REGISTER = """
        {
          "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
          "loginIdentifier": "cliente@pizzify.com",
          "roles": [ "CUSTOMER" ],
          "status": "ACTIVE",
          "createdAt": "2026-12-09T20:30:00Z",
          "updatedAt": "2026-12-09T20:30:00Z"
        }""";

    static final String SUCCESS_LOGIN = """
        {
          "accessToken": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJjbGllbnRlQHBpenppZnkuY29tIn0.0HxQ2F8m1u8N9A",
          "tokenType": "Bearer",
          "expiresAt": "2026-12-09T21:30:00Z",
          "roles": [ "CUSTOMER" ]
        }""";

    static final String PROBLEM_VALIDATION = """
        {
          "title": "Unprocessable Entity",
          "status": 422,
          "detail": "Dados inválidos.",
          "path": "/api/v1/auth/login",
          "errors": [ { "field": "loginIdentifier", "message": "O identificador de login é obrigatório." } ]
        }""";

    static final String PROBLEM_REGISTER_VALIDATION = """
        {
          "title": "Unprocessable Entity",
          "status": 422,
          "detail": "Dados inválidos.",
          "path": "/api/v1/auth/register",
          "errors": [ { "field": "password", "message": "A senha é obrigatória." } ]
        }""";

    static final String PROBLEM_CREDENTIALS_INVALID = """
        {
          "title": "Unauthorized",
          "status": 401,
          "detail": "Credenciais inválidas.",
          "path": "/api/v1/auth/login"
        }""";

    static final String PROBLEM_LOGIN_DUPLICATE = """
        {
          "title": "Conflict",
          "status": 409,
          "detail": "Já existe uma conta com esse identificador de login.",
          "path": "/api/v1/auth/register"
        }""";
}
