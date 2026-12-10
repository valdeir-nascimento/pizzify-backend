package com.pizzify.inventory.presentation.inventory.openapi;

/**
 * Exemplos (JSON) da documentacao OpenAPI de {@code StockItemController}.
 *
 * <p>Nomes de campos em ingles; textos ao usuario em portugues. Mantidos como constantes
 * para reuso em {@code @ExampleObject} (Principio IV/V da auditoria REST).</p>
 */
final class StockItemOpenApiExamples {

    private StockItemOpenApiExamples() {
    }

    static final String SUCCESS_STOCK_ITEM = """
        {
          "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
          "name": "Mussarela",
          "unitOfMeasure": "KILOGRAM",
          "currentQuantity": 12.5,
          "minimumQuantity": 5.0,
          "belowMinimum": false,
          "status": "ACTIVE",
          "createdAt": "2026-12-09T20:30:00Z",
          "updatedAt": "2026-12-09T20:30:00Z"
        }""";

    static final String SUCCESS_MOVEMENT = """
        {
          "id": "7c9e6679-7425-40de-944b-e07fc1f90ae7",
          "stockItemId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
          "type": "ENTRY",
          "quantity": 10.0,
          "reason": "Compra do fornecedor",
          "orderId": null,
          "productId": null,
          "occurredAt": "2026-12-09T20:35:00Z"
        }""";

    static final String PROBLEM_VALIDATION = """
        {
          "title": "Unprocessable Entity",
          "status": 422,
          "detail": "Dados inválidos.",
          "path": "/api/v1/stock-items",
          "errors": [ { "field": "name", "message": "O nome do insumo é obrigatório." } ]
        }""";

    static final String PROBLEM_NOT_FOUND = """
        {
          "title": "Not Found",
          "status": 404,
          "detail": "Insumo não encontrado.",
          "path": "/api/v1/stock-items/3fa85f64-5717-4562-b3fc-2c963f66afa6"
        }""";

    static final String PROBLEM_CONFLICT = """
        {
          "title": "Conflict",
          "status": 409,
          "detail": "Já existe um insumo com esse nome.",
          "path": "/api/v1/stock-items"
        }""";

    static final String PROBLEM_MOVEMENT = """
        {
          "title": "Unprocessable Entity",
          "status": 422,
          "detail": "Saldo insuficiente para a saída solicitada.",
          "path": "/api/v1/stock-items/3fa85f64-5717-4562-b3fc-2c963f66afa6/movements",
          "errors": [ { "field": "quantity", "message": "Saldo insuficiente para a saída solicitada." } ]
        }""";

    static final String PAGE_STOCK_ITEMS = """
        {
          "content": [
            {
              "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
              "name": "Mussarela",
              "unitOfMeasure": "KILOGRAM",
              "currentQuantity": 12.5,
              "minimumQuantity": 5.0,
              "belowMinimum": false,
              "status": "ACTIVE",
              "createdAt": "2026-12-09T20:30:00Z",
              "updatedAt": "2026-12-09T20:30:00Z"
            }
          ],
          "metadata": { "page": 0, "size": 20, "totalElements": 1, "totalPages": 1 }
        }""";

    static final String LOW_STOCK_LIST = """
        [
          {
            "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
            "name": "Mussarela",
            "unitOfMeasure": "KILOGRAM",
            "currentQuantity": 1.5,
            "minimumQuantity": 5.0,
            "missingToMinimum": 3.5,
            "rupture": false,
            "status": "ACTIVE"
          }
        ]""";

    static final String PAGE_MOVEMENTS = """
        {
          "content": [
            {
              "id": "7c9e6679-7425-40de-944b-e07fc1f90ae7",
              "stockItemId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
              "type": "ENTRY",
              "quantity": 10.0,
              "reason": "Compra do fornecedor",
              "orderId": null,
              "productId": null,
              "occurredAt": "2026-12-09T20:35:00Z"
            }
          ],
          "metadata": { "page": 0, "size": 20, "totalElements": 1, "totalPages": 1 }
        }""";
}
