package com.pizzify.kitchen.presentation.kitchen.openapi;

final class KitchenOpenApiExamples {

    private KitchenOpenApiExamples() {
    }

    static final String SUCCESS_TICKET = """
        {
          "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
          "orderId": "7d1f1b2c-9a4e-4c1a-9b2d-5e6f7a8b9c0d",
          "status": "QUEUED",
          "items": [
            {
              "productId": "a1b2c3d4-e5f6-4a7b-8c9d-0e1f2a3b4c5d",
              "productName": "Pizza Margherita",
              "quantity": 2
            }
          ],
          "openedAt": "2026-12-09T20:30:00Z",
          "startedAt": null,
          "readyAt": null,
          "cancelledAt": null
        }""";

    static final String PROBLEM_VALIDATION = """
        {
          "title": "Unprocessable Entity",
          "status": 422,
          "detail": "Dados inválidos.",
          "path": "/api/v1/kitchen/tickets",
          "errors": [ { "field": "orderId", "message": "O pedido é obrigatório." } ]
        }""";

    static final String PROBLEM_NOT_FOUND = """
        {
          "title": "Not Found",
          "status": 404,
          "detail": "Comanda não encontrada.",
          "path": "/api/v1/kitchen/tickets/3fa85f64-5717-4562-b3fc-2c963f66afa6"
        }""";

    static final String PROBLEM_ALREADY_EXISTS = """
        {
          "title": "Conflict",
          "status": 409,
          "detail": "Já existe uma comanda para este pedido.",
          "path": "/api/v1/kitchen/tickets"
        }""";

    static final String PROBLEM_TRANSITION_INVALID = """
        {
          "title": "Conflict",
          "status": 409,
          "detail": "Transição de produção inválida.",
          "path": "/api/v1/kitchen/tickets/3fa85f64-5717-4562-b3fc-2c963f66afa6/start"
        }""";

    static final String PROBLEM_CANCEL_NOT_ALLOWED = """
        {
          "title": "Conflict",
          "status": 409,
          "detail": "Comanda não pode ser cancelada neste estado.",
          "path": "/api/v1/kitchen/tickets/3fa85f64-5717-4562-b3fc-2c963f66afa6/cancel"
        }""";

    static final String PAGE_TICKETS = """
        {
          "content": [
            {
              "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
              "orderId": "7d1f1b2c-9a4e-4c1a-9b2d-5e6f7a8b9c0d",
              "status": "QUEUED",
              "items": [
                {
                  "productId": "a1b2c3d4-e5f6-4a7b-8c9d-0e1f2a3b4c5d",
                  "productName": "Pizza Margherita",
                  "quantity": 2
                }
              ],
              "openedAt": "2026-12-09T20:30:00Z",
              "startedAt": null,
              "readyAt": null,
              "cancelledAt": null
            }
          ],
          "metadata": { "page": 0, "size": 20, "totalElements": 1, "totalPages": 1 }
        }""";
}
