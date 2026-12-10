package com.pizzify.product.presentation.product.openapi;

/**
 * Exemplos (JSON) da documentacao OpenAPI de {@code ProductController}.
 *
 * <p>Nomes de campos em ingles; textos ao usuario em portugues. Mantidos como constantes
 * para reuso em {@code @ExampleObject} (Principio IV/V da auditoria REST).</p>
 */
final class ProductOpenApiExamples {

    private ProductOpenApiExamples() {
    }

    static final String SUCCESS_PRODUCT = """
        {
          "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
          "name": "Pizza Margherita",
          "description": "Molho de tomate, muçarela de búfala e manjericão fresco.",
          "categoryId": "9c858901-8a57-4791-81fe-4c455b099bc9",
          "price": 59.90,
          "availability": "AVAILABLE",
          "createdAt": "2026-12-09T20:30:00Z",
          "updatedAt": "2026-12-09T20:30:00Z"
        }""";

    static final String PROBLEM_VALIDATION = """
        {
          "title": "Unprocessable Entity",
          "status": 422,
          "detail": "Dados inválidos.",
          "path": "/api/v1/products",
          "errors": [ { "field": "name", "message": "O nome do produto é obrigatório." } ]
        }""";

    static final String PROBLEM_NOT_FOUND = """
        {
          "title": "Not Found",
          "status": 404,
          "detail": "Produto não encontrado.",
          "path": "/api/v1/products/3fa85f64-5717-4562-b3fc-2c963f66afa6"
        }""";

    static final String PROBLEM_CONFLICT = """
        {
          "title": "Conflict",
          "status": 409,
          "detail": "Transição de situação inválida para o produto.",
          "path": "/api/v1/products/3fa85f64-5717-4562-b3fc-2c963f66afa6/deactivate"
        }""";

    static final String PAGE_PRODUCTS = """
        {
          "content": [
            {
              "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
              "name": "Pizza Margherita",
              "description": "Molho de tomate, muçarela de búfala e manjericão fresco.",
              "categoryId": "9c858901-8a57-4791-81fe-4c455b099bc9",
              "price": 59.90,
              "availability": "AVAILABLE",
              "createdAt": "2026-12-09T20:30:00Z",
              "updatedAt": "2026-12-09T20:30:00Z"
            }
          ],
          "metadata": { "page": 0, "size": 20, "totalElements": 1, "totalPages": 1 }
        }""";
}
