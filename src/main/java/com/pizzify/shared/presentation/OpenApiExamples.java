package com.pizzify.shared.presentation;

/**
 * Exemplos de corpo de resposta de erro ({@code application/problem+json}) reutilizados na
 * documentação OpenAPI das interfaces {@code *ControllerOpenApi}. Centraliza os erros
 * transversais (401/403) para manter a doc consistente entre os contextos.
 */
public final class OpenApiExamples {

    private OpenApiExamples() {
    }

    /** Media type dos corpos de erro da API. */
    public static final String PROBLEM_JSON = "application/problem+json";

    /** 401 — requisição sem credencial (token Bearer ausente ou inválido). */
    public static final String PROBLEM_UNAUTHORIZED = """
        {
          "title": "Unauthorized",
          "status": 401,
          "detail": "Autenticação necessária."
        }""";

    /** 403 — autenticado, mas sem permissão (papel insuficiente) para a operação. */
    public static final String PROBLEM_FORBIDDEN = """
        {
          "title": "Forbidden",
          "status": 403,
          "detail": "Acesso negado para o seu perfil."
        }""";
}
