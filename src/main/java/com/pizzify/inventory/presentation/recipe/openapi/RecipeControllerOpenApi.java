package com.pizzify.inventory.presentation.recipe.openapi;

import com.pizzify.inventory.presentation.recipe.request.DefineRecipeRequest;
import com.pizzify.shared.presentation.OpenApiExamples;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

/**
 * Documentação OpenAPI do {@code RecipeController} (Princípio III: doc isolada do controller).
 * As anotações Swagger vivem aqui; o controller apenas implementa a interface e mantém os
 * mapeamentos Spring MVC. Textos em português; nomes técnicos em inglês (Princípio V).
 */
@Tag(name = "Estoque — Ficha técnica",
    description = "Ficha técnica dos produtos: insumos e quantidade por unidade produzida.")
@SecurityRequirement(name = "bearer-jwt")
public interface RecipeControllerOpenApi {

    @Operation(summary = "Define a ficha técnica de um produto",
        description = "Substitui a ficha técnica do produto pelo conjunto de insumos informado, com a "
            + "quantidade consumida por unidade produzida. O produto deve existir e as quantidades ser positivas.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Ficha técnica definida.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Ficha", value = RecipeOpenApiExamples.SUCCESS_RECIPE))),
        @ApiResponse(responseCode = "422",
            description = "Produto inexistente ou item da ficha inválido.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Validação", value = RecipeOpenApiExamples.PROBLEM_VALIDATION))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> define(
        @Parameter(description = "Identificador do produto.") UUID productId,
        DefineRecipeRequest request);

    @Operation(summary = "Busca a ficha técnica de um produto",
        description = "Retorna a ficha técnica (insumos e quantidades) de um produto.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Ficha técnica encontrada.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Ficha", value = RecipeOpenApiExamples.SUCCESS_RECIPE))),
        @ApiResponse(responseCode = "404", description = "Ficha técnica não encontrada.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrada", value = RecipeOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer KITCHEN, MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> getByProduct(
        @Parameter(description = "Identificador do produto.") UUID productId);
}
