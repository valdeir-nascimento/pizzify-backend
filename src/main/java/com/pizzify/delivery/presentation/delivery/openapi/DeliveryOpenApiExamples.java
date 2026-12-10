package com.pizzify.delivery.presentation.delivery.openapi;

/**
 * Exemplos (JSON) da documentacao OpenAPI de {@code DeliveryController}.
 *
 * <p>Nomes de campos em ingles; textos ao usuario em portugues. Mantidos como constantes
 * para reuso em {@code @ExampleObject} (Principio IV/V da auditoria REST).</p>
 */
final class DeliveryOpenApiExamples {

    private DeliveryOpenApiExamples() {
    }

    static final String SUCCESS_AWAITING = """
        {
          "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
          "orderId": "9c858901-8a57-4791-81fe-4c455b099bc9",
          "status": "AWAITING_DISPATCH",
          "courierId": null,
          "address": {
            "street": "Rua das Flores",
            "number": "123",
            "complement": "Apto 45",
            "district": "Centro",
            "city": "São Paulo",
            "state": "SP",
            "zipCode": "01001000"
          },
          "contact": { "name": "Maria Souza", "phone": "+55 11 97777-6666" },
          "failureReason": null,
          "openedAt": "2026-12-09T20:30:00Z",
          "dispatchedAt": null,
          "deliveredAt": null,
          "failedAt": null
        }""";

    static final String SUCCESS_EN_ROUTE = """
        {
          "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
          "orderId": "9c858901-8a57-4791-81fe-4c455b099bc9",
          "status": "EN_ROUTE",
          "courierId": "7d1f2c3e-1111-4a22-9b33-55ee77aa99bb",
          "address": {
            "street": "Rua das Flores",
            "number": "123",
            "complement": "Apto 45",
            "district": "Centro",
            "city": "São Paulo",
            "state": "SP",
            "zipCode": "01001000"
          },
          "contact": { "name": "Maria Souza", "phone": "+55 11 97777-6666" },
          "failureReason": null,
          "openedAt": "2026-12-09T20:30:00Z",
          "dispatchedAt": "2026-12-09T20:40:00Z",
          "deliveredAt": null,
          "failedAt": null
        }""";

    static final String SUCCESS_DELIVERED = """
        {
          "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
          "orderId": "9c858901-8a57-4791-81fe-4c455b099bc9",
          "status": "DELIVERED",
          "courierId": "7d1f2c3e-1111-4a22-9b33-55ee77aa99bb",
          "address": {
            "street": "Rua das Flores",
            "number": "123",
            "complement": "Apto 45",
            "district": "Centro",
            "city": "São Paulo",
            "state": "SP",
            "zipCode": "01001000"
          },
          "contact": { "name": "Maria Souza", "phone": "+55 11 97777-6666" },
          "failureReason": null,
          "openedAt": "2026-12-09T20:30:00Z",
          "dispatchedAt": "2026-12-09T20:40:00Z",
          "deliveredAt": "2026-12-09T21:05:00Z",
          "failedAt": null
        }""";

    static final String SUCCESS_FAILED = """
        {
          "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
          "orderId": "9c858901-8a57-4791-81fe-4c455b099bc9",
          "status": "FAILED",
          "courierId": "7d1f2c3e-1111-4a22-9b33-55ee77aa99bb",
          "address": {
            "street": "Rua das Flores",
            "number": "123",
            "complement": "Apto 45",
            "district": "Centro",
            "city": "São Paulo",
            "state": "SP",
            "zipCode": "01001000"
          },
          "contact": { "name": "Maria Souza", "phone": "+55 11 97777-6666" },
          "failureReason": "Cliente ausente no endereço.",
          "openedAt": "2026-12-09T20:30:00Z",
          "dispatchedAt": "2026-12-09T20:40:00Z",
          "deliveredAt": null,
          "failedAt": "2026-12-09T21:00:00Z"
        }""";

    static final String PROBLEM_ORDER_PHASE = """
        {
          "title": "Unprocessable Entity",
          "status": 422,
          "detail": "O pedido não está na fase de entrega.",
          "path": "/api/v1/deliveries",
          "errors": [ { "field": "orderId", "message": "O pedido não está na fase de entrega." } ]
        }""";

    static final String PROBLEM_COURIER_INACTIVE = """
        {
          "title": "Unprocessable Entity",
          "status": 422,
          "detail": "O entregador está inativo.",
          "path": "/api/v1/deliveries/3fa85f64-5717-4562-b3fc-2c963f66afa6/dispatch",
          "errors": [ { "field": "courierId", "message": "O entregador está inativo." } ]
        }""";

    static final String PROBLEM_FAIL_REASON = """
        {
          "title": "Unprocessable Entity",
          "status": 422,
          "detail": "Dados inválidos.",
          "path": "/api/v1/deliveries/3fa85f64-5717-4562-b3fc-2c963f66afa6/fail",
          "errors": [ { "field": "reason", "message": "O motivo da falha é obrigatório." } ]
        }""";

    static final String PROBLEM_NOT_FOUND = """
        {
          "title": "Not Found",
          "status": 404,
          "detail": "Entrega não encontrada.",
          "path": "/api/v1/deliveries/3fa85f64-5717-4562-b3fc-2c963f66afa6"
        }""";

    static final String PROBLEM_ALREADY_EXISTS = """
        {
          "title": "Conflict",
          "status": 409,
          "detail": "Já existe uma entrega para este pedido.",
          "path": "/api/v1/deliveries"
        }""";

    static final String PROBLEM_TRANSITION = """
        {
          "title": "Conflict",
          "status": 409,
          "detail": "A transição de situação da entrega não é permitida a partir do estado atual.",
          "path": "/api/v1/deliveries/3fa85f64-5717-4562-b3fc-2c963f66afa6/dispatch"
        }""";

    static final String PAGE_DELIVERIES = """
        {
          "content": [
            {
              "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
              "orderId": "9c858901-8a57-4791-81fe-4c455b099bc9",
              "status": "AWAITING_DISPATCH",
              "courierId": null,
              "address": {
                "street": "Rua das Flores",
                "number": "123",
                "complement": "Apto 45",
                "district": "Centro",
                "city": "São Paulo",
                "state": "SP",
                "zipCode": "01001000"
              },
              "contact": { "name": "Maria Souza", "phone": "+55 11 97777-6666" },
              "failureReason": null,
              "openedAt": "2026-12-09T20:30:00Z",
              "dispatchedAt": null,
              "deliveredAt": null,
              "failedAt": null
            }
          ],
          "metadata": { "page": 0, "size": 20, "totalElements": 1, "totalPages": 1 }
        }""";
}
