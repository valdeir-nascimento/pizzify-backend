package com.pizzify.order.presentation.order.openapi;

final class OrderOpenApiExamples {

    private OrderOpenApiExamples() {
    }

    static final String SUCCESS_ORDER = """
        {
          "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
          "customerId": "7d1f1b2c-9a4e-4c1a-9b2d-5e6f7a8b9c0d",
          "customerName": "Maria Souza",
          "customerPhone": "11988887777",
          "deliveryType": "DELIVERY",
          "deliveryAddress": {
            "street": "Rua das Flores",
            "number": "123",
            "complement": "Apto 45",
            "district": "Centro",
            "city": "São Paulo",
            "state": "SP",
            "zipCode": "01001000"
          },
          "items": [
            {
              "productId": "a1b2c3d4-e5f6-4a7b-8c9d-0e1f2a3b4c5d",
              "productName": "Pizza Margherita",
              "unitPrice": 39.90,
              "quantity": 2,
              "subtotal": 79.80
            }
          ],
          "total": 79.80,
          "status": "RECEIVED",
          "createdAt": "2026-12-09T20:30:00Z",
          "updatedAt": "2026-12-09T20:30:00Z"
        }""";

    static final String PROBLEM_VALIDATION = """
        {
          "title": "Unprocessable Entity",
          "status": 422,
          "detail": "Dados inválidos.",
          "path": "/api/v1/orders",
          "errors": [ { "field": "items", "message": "Ao menos um item é obrigatório." } ]
        }""";

    static final String PROBLEM_NOT_FOUND = """
        {
          "title": "Not Found",
          "status": 404,
          "detail": "Pedido não encontrado.",
          "path": "/api/v1/orders/3fa85f64-5717-4562-b3fc-2c963f66afa6"
        }""";

    static final String PROBLEM_TRANSITION_INVALID = """
        {
          "title": "Conflict",
          "status": 409,
          "detail": "Transição de status inválida.",
          "path": "/api/v1/orders/3fa85f64-5717-4562-b3fc-2c963f66afa6/advance"
        }""";

    static final String PROBLEM_CANCEL_NOT_ALLOWED = """
        {
          "title": "Conflict",
          "status": 409,
          "detail": "Pedido não pode ser cancelado neste estado.",
          "path": "/api/v1/orders/3fa85f64-5717-4562-b3fc-2c963f66afa6/cancel"
        }""";

    static final String PAGE_ORDERS = """
        {
          "content": [
            {
              "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
              "customerId": "7d1f1b2c-9a4e-4c1a-9b2d-5e6f7a8b9c0d",
              "customerName": "Maria Souza",
              "customerPhone": "11988887777",
              "deliveryType": "DELIVERY",
              "deliveryAddress": {
                "street": "Rua das Flores",
                "number": "123",
                "complement": "Apto 45",
                "district": "Centro",
                "city": "São Paulo",
                "state": "SP",
                "zipCode": "01001000"
              },
              "items": [
                {
                  "productId": "a1b2c3d4-e5f6-4a7b-8c9d-0e1f2a3b4c5d",
                  "productName": "Pizza Margherita",
                  "unitPrice": 39.90,
                  "quantity": 2,
                  "subtotal": 79.80
                }
              ],
              "total": 79.80,
              "status": "RECEIVED",
              "createdAt": "2026-12-09T20:30:00Z",
              "updatedAt": "2026-12-09T20:30:00Z"
            }
          ],
          "metadata": { "page": 0, "size": 20, "totalElements": 1, "totalPages": 1 }
        }""";
}
