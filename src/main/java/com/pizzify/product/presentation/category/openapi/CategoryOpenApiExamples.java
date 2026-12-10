package com.pizzify.product.presentation.category.openapi;

final class CategoryOpenApiExamples {

    private CategoryOpenApiExamples() {
    }

    static final String SUCCESS_CATEGORY = """
        {
          "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
          "name": "Pizzas Salgadas",
          "status": "ACTIVE",
          "createdAt": "2026-12-09T20:30:00Z",
          "updatedAt": "2026-12-09T20:30:00Z"
        }""";

    static final String PROBLEM_VALIDATION = """
        {
          "title": "Unprocessable Entity",
          "status": 422,
          "detail": "Dados inválidos.",
          "path": "/api/v1/categories",
          "errors": [ { "field": "name", "message": "O nome da categoria é obrigatório." } ]
        }""";

    static final String PROBLEM_NOT_FOUND = """
        {
          "title": "Not Found",
          "status": 404,
          "detail": "Categoria não encontrada.",
          "path": "/api/v1/categories/3fa85f64-5717-4562-b3fc-2c963f66afa6"
        }""";

    static final String PROBLEM_CONFLICT = """
        {
          "title": "Conflict",
          "status": 409,
          "detail": "Já existe uma categoria com esse nome.",
          "path": "/api/v1/categories"
        }""";

    static final String PAGE_CATEGORIES = """
        {
          "content": [
            {
              "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
              "name": "Pizzas Salgadas",
              "status": "ACTIVE",
              "createdAt": "2026-12-09T20:30:00Z",
              "updatedAt": "2026-12-09T20:30:00Z"
            }
          ],
          "metadata": { "page": 0, "size": 20, "totalElements": 1, "totalPages": 1 }
        }""";
}
