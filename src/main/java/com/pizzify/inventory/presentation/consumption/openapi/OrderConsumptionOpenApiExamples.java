package com.pizzify.inventory.presentation.consumption.openapi;

final class OrderConsumptionOpenApiExamples {

    private OrderConsumptionOpenApiExamples() {
    }

    static final String SUCCESS_CONSUMPTION = """
        {
          "id": "4d6f8a1b-2c3d-4e5f-8a9b-0c1d2e3f4a5b",
          "orderId": "c3d4e5f6-7890-4abc-9def-0123456789ab",
          "consumedAt": "2026-12-09T20:45:00Z",
          "lines": [
            {
              "productId": "b2c3d4e5-6789-4abc-9def-0123456789ab",
              "stockItemId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
              "quantity": 0.4,
              "ignored": false
            }
          ]
        }""";

    static final String PROBLEM_ORDER_NOT_FOUND = """
        {
          "title": "Not Found",
          "status": 404,
          "detail": "Pedido não encontrado.",
          "path": "/api/v1/order-consumptions"
        }""";

    static final String PROBLEM_CONSUMPTION_NOT_FOUND = """
        {
          "title": "Not Found",
          "status": 404,
          "detail": "Consumo do pedido não encontrado.",
          "path": "/api/v1/order-consumptions/by-order/c3d4e5f6-7890-4abc-9def-0123456789ab"
        }""";

    static final String PROBLEM_CONFLICT = """
        {
          "title": "Conflict",
          "status": 409,
          "detail": "O pedido já teve a baixa de insumos registrada.",
          "path": "/api/v1/order-consumptions"
        }""";

    static final String PROBLEM_VALIDATION = """
        {
          "title": "Unprocessable Entity",
          "status": 422,
          "detail": "Dados inválidos.",
          "path": "/api/v1/order-consumptions",
          "errors": [ { "field": "orderId", "message": "O pedido é obrigatório." } ]
        }""";
}
