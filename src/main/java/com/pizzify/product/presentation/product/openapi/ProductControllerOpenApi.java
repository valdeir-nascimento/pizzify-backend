package com.pizzify.product.presentation.product.openapi;

import com.pizzify.product.domain.enums.ProductAvailability;
import com.pizzify.product.presentation.product.request.CreateProductRequest;
import com.pizzify.product.presentation.product.request.UpdateProductRequest;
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
 * Documentação OpenAPI do {@code ProductController} (Princípio III: doc isolada do controller).
 * As anotações Swagger vivem aqui; o controller apenas implementa a interface e mantém os
 * mapeamentos Spring MVC. Textos em português; nomes técnicos em inglês (Princípio V).
 */
@Tag(name = "Produtos", description = "Gestão dos produtos do cardápio (pizzas, bebidas e demais itens).")
@SecurityRequirement(name = "bearer-jwt")
public interface ProductControllerOpenApi {

    @Operation(summary = "Cria um produto",
        description = "Registra um novo produto no cardápio, vinculado a uma categoria. "
            + "O nome e a categoria são obrigatórios e o preço deve ser positivo.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Produto criado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Criado", value = ProductOpenApiExamples.SUCCESS_PRODUCT))),
        @ApiResponse(responseCode = "422", description = "Dados inválidos.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Validação", value = ProductOpenApiExamples.PROBLEM_VALIDATION))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> create(CreateProductRequest request);

    @Operation(summary = "Busca um produto por id",
        description = "Retorna os dados de um produto a partir do seu identificador.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Produto encontrado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Produto", value = ProductOpenApiExamples.SUCCESS_PRODUCT))),
        @ApiResponse(responseCode = "404", description = "Produto não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = ProductOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED)))
    })
    ResponseEntity<Object> getById(
        @Parameter(description = "Identificador do produto.") UUID id);

    @Operation(summary = "Lista produtos",
        description = "Lista paginada de produtos, opcionalmente filtrada por categoria e/ou disponibilidade.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Página de produtos.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Página", value = ProductOpenApiExamples.PAGE_PRODUCTS))),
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
        @Parameter(description = "Filtra pelos produtos de uma categoria. Opcional.") UUID categoryId,
        @Parameter(description = "Filtra por disponibilidade (AVAILABLE/UNAVAILABLE). Opcional.")
            ProductAvailability availability);

    @Operation(summary = "Atualiza um produto",
        description = "Altera os dados de um produto existente (nome, descrição, categoria e preço).")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Produto atualizado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Atualizado", value = ProductOpenApiExamples.SUCCESS_PRODUCT))),
        @ApiResponse(responseCode = "404", description = "Produto não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = ProductOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "422", description = "Dados inválidos.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Validação", value = ProductOpenApiExamples.PROBLEM_VALIDATION))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> update(
        @Parameter(description = "Identificador do produto.") UUID id,
        UpdateProductRequest request);

    @Operation(summary = "Desativa um produto",
        description = "Marca o produto como indisponível no cardápio, sem removê-lo.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Produto desativado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Desativado", value = ProductOpenApiExamples.SUCCESS_PRODUCT))),
        @ApiResponse(responseCode = "404", description = "Produto não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = ProductOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "409", description = "Transição de situação inválida.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Conflito", value = ProductOpenApiExamples.PROBLEM_CONFLICT))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> deactivate(
        @Parameter(description = "Identificador do produto.") UUID id);

    @Operation(summary = "Reativa um produto",
        description = "Volta o produto para a situação disponível no cardápio.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Produto reativado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Reativado", value = ProductOpenApiExamples.SUCCESS_PRODUCT))),
        @ApiResponse(responseCode = "404", description = "Produto não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = ProductOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "409", description = "Transição de situação inválida.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Conflito", value = ProductOpenApiExamples.PROBLEM_CONFLICT))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> reactivate(
        @Parameter(description = "Identificador do produto.") UUID id);
}
