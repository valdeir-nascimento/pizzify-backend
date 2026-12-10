package com.pizzify.payment.presentation.payment.openapi;

final class PaymentOpenApiExamples {

    private PaymentOpenApiExamples() {
    }

    static final String SUCCESS_PENDING = """
        {
          "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
          "orderId": "9c858901-8a57-4791-81fe-4c455b099bc9",
          "amount": 89.90,
          "method": "PIX",
          "status": "PENDING",
          "failureReason": null,
          "refundReason": null,
          "registeredAt": "2026-12-09T20:30:00Z",
          "paidAt": null,
          "failedAt": null,
          "refundedAt": null
        }""";

    static final String SUCCESS_PAID = """
        {
          "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
          "orderId": "9c858901-8a57-4791-81fe-4c455b099bc9",
          "amount": 89.90,
          "method": "PIX",
          "status": "PAID",
          "failureReason": null,
          "refundReason": null,
          "registeredAt": "2026-12-09T20:30:00Z",
          "paidAt": "2026-12-09T20:35:00Z",
          "failedAt": null,
          "refundedAt": null
        }""";

    static final String SUCCESS_FAILED = """
        {
          "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
          "orderId": "9c858901-8a57-4791-81fe-4c455b099bc9",
          "amount": 89.90,
          "method": "CARD",
          "status": "FAILED",
          "failureReason": "Cartão recusado pela operadora.",
          "refundReason": null,
          "registeredAt": "2026-12-09T20:30:00Z",
          "paidAt": null,
          "failedAt": "2026-12-09T20:36:00Z",
          "refundedAt": null
        }""";

    static final String SUCCESS_REFUNDED = """
        {
          "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
          "orderId": "9c858901-8a57-4791-81fe-4c455b099bc9",
          "amount": 89.90,
          "method": "PIX",
          "status": "REFUNDED",
          "failureReason": null,
          "refundReason": "Pedido cancelado pelo cliente.",
          "registeredAt": "2026-12-09T20:30:00Z",
          "paidAt": "2026-12-09T20:35:00Z",
          "failedAt": null,
          "refundedAt": "2026-12-09T21:00:00Z"
        }""";

    static final String PROBLEM_VALIDATION = """
        {
          "title": "Unprocessable Entity",
          "status": 422,
          "detail": "Dados inválidos.",
          "path": "/api/v1/payments",
          "errors": [ { "field": "method", "message": "A forma de pagamento é obrigatória." } ]
        }""";

    static final String PROBLEM_ORDER = """
        {
          "title": "Unprocessable Entity",
          "status": 422,
          "detail": "O pedido está cancelado e não pode receber pagamento.",
          "path": "/api/v1/payments"
        }""";

    static final String PROBLEM_NOT_FOUND = """
        {
          "title": "Not Found",
          "status": 404,
          "detail": "Pagamento não encontrado.",
          "path": "/api/v1/payments/3fa85f64-5717-4562-b3fc-2c963f66afa6"
        }""";

    static final String PROBLEM_ALREADY_EXISTS = """
        {
          "title": "Conflict",
          "status": 409,
          "detail": "Já existe um pagamento para este pedido.",
          "path": "/api/v1/payments"
        }""";

    static final String PROBLEM_TRANSITION = """
        {
          "title": "Conflict",
          "status": 409,
          "detail": "A transição de situação do pagamento não é permitida a partir do estado atual.",
          "path": "/api/v1/payments/3fa85f64-5717-4562-b3fc-2c963f66afa6/confirm"
        }""";

    static final String PROBLEM_FAIL_REASON = """
        {
          "title": "Unprocessable Entity",
          "status": 422,
          "detail": "Dados inválidos.",
          "path": "/api/v1/payments/3fa85f64-5717-4562-b3fc-2c963f66afa6/fail",
          "errors": [ { "field": "reason", "message": "O motivo da falha é obrigatório." } ]
        }""";

    static final String PROBLEM_REFUND_REASON = """
        {
          "title": "Unprocessable Entity",
          "status": 422,
          "detail": "Dados inválidos.",
          "path": "/api/v1/payments/3fa85f64-5717-4562-b3fc-2c963f66afa6/refund",
          "errors": [ { "field": "reason", "message": "O motivo do estorno é obrigatório." } ]
        }""";

    static final String PAGE_PAYMENTS = """
        {
          "content": [
            {
              "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
              "orderId": "9c858901-8a57-4791-81fe-4c455b099bc9",
              "amount": 89.90,
              "method": "PIX",
              "status": "PENDING",
              "failureReason": null,
              "refundReason": null,
              "registeredAt": "2026-12-09T20:30:00Z",
              "paidAt": null,
              "failedAt": null,
              "refundedAt": null
            }
          ],
          "metadata": { "page": 0, "size": 20, "totalElements": 1, "totalPages": 1 }
        }""";
}
