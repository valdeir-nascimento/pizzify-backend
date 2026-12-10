package com.pizzify.identity.presentation.account.openapi;

final class AccountOpenApiExamples {

    private AccountOpenApiExamples() {
    }

    static final String SUCCESS_ACCOUNT = """
        {
          "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
          "loginIdentifier": "gerente@pizzify.com",
          "roles": [ "MANAGER" ],
          "status": "ACTIVE",
          "createdAt": "2026-12-09T20:30:00Z",
          "updatedAt": "2026-12-09T20:30:00Z"
        }""";

    static final String SUCCESS_ACCOUNT_INACTIVE = """
        {
          "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
          "loginIdentifier": "gerente@pizzify.com",
          "roles": [ "MANAGER" ],
          "status": "INACTIVE",
          "createdAt": "2026-12-09T20:30:00Z",
          "updatedAt": "2026-12-09T21:00:00Z"
        }""";

    static final String PROBLEM_VALIDATION = """
        {
          "title": "Unprocessable Entity",
          "status": 422,
          "detail": "Dados inválidos.",
          "path": "/api/v1/accounts",
          "errors": [ { "field": "loginIdentifier", "message": "O identificador de login é obrigatório." } ]
        }""";

    static final String PROBLEM_ROLE_INVALID = """
        {
          "title": "Unprocessable Entity",
          "status": 422,
          "detail": "Papel inválido: WIZARD.",
          "path": "/api/v1/accounts",
          "errors": [ { "field": "roles", "message": "Papel inválido: WIZARD." } ]
        }""";

    static final String PROBLEM_NOT_FOUND = """
        {
          "title": "Not Found",
          "status": 404,
          "detail": "Conta não encontrada.",
          "path": "/api/v1/accounts/3fa85f64-5717-4562-b3fc-2c963f66afa6"
        }""";

    static final String PROBLEM_LOGIN_DUPLICATE = """
        {
          "title": "Conflict",
          "status": 409,
          "detail": "Já existe uma conta com esse identificador de login.",
          "path": "/api/v1/accounts"
        }""";

    static final String PROBLEM_INVALID_TRANSITION = """
        {
          "title": "Unprocessable Entity",
          "status": 422,
          "detail": "A conta já está ativa.",
          "path": "/api/v1/accounts/3fa85f64-5717-4562-b3fc-2c963f66afa6/reactivate"
        }""";

    static final String PAGE_ACCOUNTS = """
        {
          "content": [
            {
              "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
              "loginIdentifier": "gerente@pizzify.com",
              "roles": [ "MANAGER" ],
              "status": "ACTIVE",
              "createdAt": "2026-12-09T20:30:00Z",
              "updatedAt": "2026-12-09T20:30:00Z"
            }
          ],
          "metadata": { "page": 0, "size": 20, "totalElements": 1, "totalPages": 1 }
        }""";
}
