package com.pizzify.product.presentation.category.openapi;

import com.pizzify.product.domain.enums.CategoryStatus;
import com.pizzify.product.presentation.category.request.CreateCategoryRequest;
import com.pizzify.product.presentation.category.request.UpdateCategoryRequest;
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

@Tag(name = "Categorias", description = "Gestão das categorias do cardápio (agrupam os produtos).")
@SecurityRequirement(name = "bearer-jwt")
public interface CategoryControllerOpenApi {

    @Operation(summary = "Cria uma categoria",
        description = "Registra uma nova categoria do cardápio. O nome é obrigatório e deve ser único.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Categoria criada.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Criada", value = CategoryOpenApiExamples.SUCCESS_CATEGORY))),
        @ApiResponse(responseCode = "422", description = "Dados inválidos.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Validação", value = CategoryOpenApiExamples.PROBLEM_VALIDATION))),
        @ApiResponse(responseCode = "409", description = "Nome de categoria já existente.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Conflito", value = CategoryOpenApiExamples.PROBLEM_CONFLICT))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> create(CreateCategoryRequest request);

    @Operation(summary = "Busca uma categoria por id",
        description = "Retorna os dados de uma categoria a partir do seu identificador.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Categoria encontrada.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Categoria", value = CategoryOpenApiExamples.SUCCESS_CATEGORY))),
        @ApiResponse(responseCode = "404", description = "Categoria não encontrada.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrada", value = CategoryOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED)))
    })
    ResponseEntity<Object> getById(
        @Parameter(description = "Identificador da categoria.") UUID id);

    @Operation(summary = "Lista categorias",
        description = "Lista paginada de categorias, opcionalmente filtrada por situação.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Página de categorias.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Página", value = CategoryOpenApiExamples.PAGE_CATEGORIES))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> list(
        @Parameter(description = "Página (base 0).") int page,
        @Parameter(description = "Tamanho da página.") int size,
        @Parameter(description = "Filtra por situação (ACTIVE/INACTIVE). Opcional.") CategoryStatus status);

    @Operation(summary = "Atualiza uma categoria",
        description = "Altera o nome de uma categoria existente.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Categoria atualizada.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Atualizada", value = CategoryOpenApiExamples.SUCCESS_CATEGORY))),
        @ApiResponse(responseCode = "404", description = "Categoria não encontrada.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrada", value = CategoryOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "422", description = "Dados inválidos.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Validação", value = CategoryOpenApiExamples.PROBLEM_VALIDATION)))
    })
    ResponseEntity<Object> update(
        @Parameter(description = "Identificador da categoria.") UUID id,
        UpdateCategoryRequest request);

    @Operation(summary = "Desativa uma categoria",
        description = "Inativa a categoria. Produtos vinculados permanecem, mas a categoria deixa de ser ativa.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Categoria desativada.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Desativada", value = CategoryOpenApiExamples.SUCCESS_CATEGORY))),
        @ApiResponse(responseCode = "404", description = "Categoria não encontrada.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrada", value = CategoryOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "409", description = "Transição de situação inválida.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Conflito", value = CategoryOpenApiExamples.PROBLEM_CONFLICT)))
    })
    ResponseEntity<Object> deactivate(
        @Parameter(description = "Identificador da categoria.") UUID id);

    @Operation(summary = "Reativa uma categoria",
        description = "Volta a categoria para a situação ativa.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Categoria reativada.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Reativada", value = CategoryOpenApiExamples.SUCCESS_CATEGORY))),
        @ApiResponse(responseCode = "404", description = "Categoria não encontrada.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrada", value = CategoryOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "409", description = "Transição de situação inválida.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Conflito", value = CategoryOpenApiExamples.PROBLEM_CONFLICT)))
    })
    ResponseEntity<Object> reactivate(
        @Parameter(description = "Identificador da categoria.") UUID id);
}
