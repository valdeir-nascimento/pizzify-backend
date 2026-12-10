package com.pizzify.inventory.presentation.recipe.openapi;

/**
 * Exemplos (JSON) da documentacao OpenAPI de {@code RecipeController}.
 *
 * <p>Nomes de campos em ingles; textos ao usuario em portugues. Mantidos como constantes
 * para reuso em {@code @ExampleObject} (Principio IV/V da auditoria REST).</p>
 */
final class RecipeOpenApiExamples {

    private RecipeOpenApiExamples() {
    }

    static final String SUCCESS_RECIPE = """
        {
          "id": "9a7c2f10-4d5e-4a2b-8c3d-1e2f3a4b5c6d",
          "productId": "b2c3d4e5-6789-4abc-9def-0123456789ab",
          "items": [
            { "stockItemId": "3fa85f64-5717-4562-b3fc-2c963f66afa6", "quantityPerUnit": 0.2 },
            { "stockItemId": "7c9e6679-7425-40de-944b-e07fc1f90ae7", "quantityPerUnit": 0.15 }
          ]
        }""";

    static final String PROBLEM_VALIDATION = """
        {
          "title": "Unprocessable Entity",
          "status": 422,
          "detail": "Produto não encontrado para a ficha técnica.",
          "path": "/api/v1/recipes/b2c3d4e5-6789-4abc-9def-0123456789ab",
          "errors": [ { "field": "productId", "message": "Produto não encontrado para a ficha técnica." } ]
        }""";

    static final String PROBLEM_NOT_FOUND = """
        {
          "title": "Not Found",
          "status": 404,
          "detail": "Ficha técnica não encontrada.",
          "path": "/api/v1/recipes/b2c3d4e5-6789-4abc-9def-0123456789ab"
        }""";
}
