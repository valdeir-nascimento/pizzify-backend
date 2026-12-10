package com.pizzify.customer.presentation.customer.openapi;


final class CustomerOpenApiExamples {

    private CustomerOpenApiExamples() {
    }

    static final String SUCCESS_CUSTOMER = """
        {
          "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
          "name": "Maria Silva",
          "email": "maria.silva@example.com",
          "phone": "+55 11 98765-4321",
          "status": "ACTIVE",
          "addresses": [
            {
              "id": "9c1f2a7e-4d3b-4c6a-8e2f-1b5c9d0e7a34",
              "street": "Rua das Flores",
              "number": "123",
              "complement": "Apto 45",
              "district": "Centro",
              "city": "São Paulo",
              "state": "SP",
              "zipCode": "01001-000",
              "default": true
            }
          ],
          "createdAt": "2026-12-09T20:30:00Z",
          "updatedAt": "2026-12-09T20:30:00Z"
        }""";

    static final String PROBLEM_VALIDATION = """
        {
          "title": "Unprocessable Entity",
          "status": 422,
          "detail": "Dados inválidos.",
          "path": "/api/v1/customers",
          "errors": [ { "field": "email", "message": "E-mail inválido." } ]
        }""";

    static final String PROBLEM_NOT_FOUND = """
        {
          "title": "Not Found",
          "status": 404,
          "detail": "Cliente não encontrado.",
          "path": "/api/v1/customers/3fa85f64-5717-4562-b3fc-2c963f66afa6"
        }""";

    static final String PROBLEM_EMAIL_DUPLICATED = """
        {
          "title": "Conflict",
          "status": 409,
          "detail": "Já existe um cliente com esse e-mail.",
          "path": "/api/v1/customers"
        }""";

    static final String PROBLEM_ALREADY_INACTIVE = """
        {
          "title": "Conflict",
          "status": 409,
          "detail": "Cliente já está inativo.",
          "path": "/api/v1/customers/3fa85f64-5717-4562-b3fc-2c963f66afa6"
        }""";

    static final String PAGE_CUSTOMERS = """
        {
          "content": [
            {
              "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
              "name": "Maria Silva",
              "email": "maria.silva@example.com",
              "phone": "+55 11 98765-4321",
              "status": "ACTIVE",
              "addresses": [
                {
                  "id": "9c1f2a7e-4d3b-4c6a-8e2f-1b5c9d0e7a34",
                  "street": "Rua das Flores",
                  "number": "123",
                  "complement": "Apto 45",
                  "district": "Centro",
                  "city": "São Paulo",
                  "state": "SP",
                  "zipCode": "01001-000",
                  "default": true
                }
              ],
              "createdAt": "2026-12-09T20:30:00Z",
              "updatedAt": "2026-12-09T20:30:00Z"
            }
          ],
          "metadata": { "page": 0, "size": 20, "totalElements": 1, "totalPages": 1 }
        }""";
}
