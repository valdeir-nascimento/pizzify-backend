package com.pizzify.notification.presentation.notification.openapi;

final class NotificationOpenApiExamples {

    private NotificationOpenApiExamples() {
    }

    static final String SUCCESS_NOTIFICATION = """
        {
          "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
          "orderId": "7d2e3f41-5a6b-4c7d-8e9f-0a1b2c3d4e5f",
          "customerId": "1a2b3c4d-5e6f-4a7b-8c9d-0e1f2a3b4c5d",
          "recipientName": "Maria Silva",
          "recipientAddress": "maria.silva@example.com",
          "channel": "EMAIL",
          "event": "ORDER_CONFIRMED",
          "content": "Seu pedido foi confirmado e já está sendo preparado.",
          "status": "SENT",
          "attemptCount": 1,
          "lastFailureReason": null,
          "createdAt": "2026-12-09T20:30:00Z",
          "updatedAt": "2026-12-09T20:30:01Z",
          "lastAttemptAt": "2026-12-09T20:30:01Z"
        }""";

    static final String PROBLEM_VALIDATION = """
        {
          "title": "Unprocessable Entity",
          "status": 422,
          "detail": "Dados inválidos.",
          "path": "/api/v1/notifications",
          "errors": [ { "field": "channel", "message": "O cliente não possui contato para o canal informado." } ]
        }""";

    static final String PROBLEM_ORDER_NOT_FOUND = """
        {
          "title": "Not Found",
          "status": 404,
          "detail": "Pedido não encontrado.",
          "path": "/api/v1/notifications"
        }""";

    static final String PROBLEM_NOT_FOUND = """
        {
          "title": "Not Found",
          "status": 404,
          "detail": "Notificação não encontrada.",
          "path": "/api/v1/notifications/3fa85f64-5717-4562-b3fc-2c963f66afa6"
        }""";

    static final String PROBLEM_DUPLICATE = """
        {
          "title": "Conflict",
          "status": 409,
          "detail": "Já existe um aviso para este pedido, evento e canal.",
          "path": "/api/v1/notifications"
        }""";

    static final String PROBLEM_ALREADY_SENT = """
        {
          "title": "Conflict",
          "status": 409,
          "detail": "A notificação já foi enviada e não pode ser reenviada.",
          "path": "/api/v1/notifications/3fa85f64-5717-4562-b3fc-2c963f66afa6/retry"
        }""";

    static final String PAGE_NOTIFICATIONS = """
        {
          "content": [
            {
              "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
              "orderId": "7d2e3f41-5a6b-4c7d-8e9f-0a1b2c3d4e5f",
              "customerId": "1a2b3c4d-5e6f-4a7b-8c9d-0e1f2a3b4c5d",
              "recipientName": "Maria Silva",
              "recipientAddress": "maria.silva@example.com",
              "channel": "EMAIL",
              "event": "ORDER_CONFIRMED",
              "content": "Seu pedido foi confirmado e já está sendo preparado.",
              "status": "SENT",
              "attemptCount": 1,
              "lastFailureReason": null,
              "createdAt": "2026-12-09T20:30:00Z",
              "updatedAt": "2026-12-09T20:30:01Z",
              "lastAttemptAt": "2026-12-09T20:30:01Z"
            }
          ],
          "metadata": { "page": 0, "size": 20, "totalElements": 1, "totalPages": 1 }
        }""";
}
