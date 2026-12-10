package com.pizzify.inventory.presentation.inventory.openapi;

import com.pizzify.inventory.domain.enums.MovementType;
import com.pizzify.inventory.domain.enums.StockItemStatus;
import com.pizzify.inventory.presentation.inventory.request.AdjustStockRequest;
import com.pizzify.inventory.presentation.inventory.request.CreateStockItemRequest;
import com.pizzify.inventory.presentation.inventory.request.RegisterMovementRequest;
import com.pizzify.inventory.presentation.inventory.request.UpdateStockItemRequest;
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

import java.time.Instant;
import java.util.UUID;

/**
 * Documentação OpenAPI do {@code StockItemController} (Princípio III: doc isolada do controller).
 * As anotações Swagger vivem aqui; o controller apenas implementa a interface e mantém os
 * mapeamentos Spring MVC. Textos em português; nomes técnicos em inglês (Princípio V).
 */
@Tag(name = "Estoque — Insumos",
    description = "Cadastro de insumos, saldo, movimentações e ajuste de inventário.")
@SecurityRequirement(name = "bearer-jwt")
public interface StockItemControllerOpenApi {

    @Operation(summary = "Cria um insumo",
        description = "Registra um novo insumo de estoque com nome, unidade de medida e quantidade mínima. "
            + "O nome deve ser único.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Insumo criado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Criado", value = StockItemOpenApiExamples.SUCCESS_STOCK_ITEM))),
        @ApiResponse(responseCode = "422", description = "Dados inválidos.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Validação", value = StockItemOpenApiExamples.PROBLEM_VALIDATION))),
        @ApiResponse(responseCode = "409", description = "Nome de insumo já existente.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Conflito", value = StockItemOpenApiExamples.PROBLEM_CONFLICT))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> create(CreateStockItemRequest request);

    @Operation(summary = "Lista insumos",
        description = "Lista paginada de insumos, opcionalmente filtrada por situação e/ou por nome.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Página de insumos.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Página", value = StockItemOpenApiExamples.PAGE_STOCK_ITEMS))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer KITCHEN, MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> list(
        @Parameter(description = "Página (base 0).") int page,
        @Parameter(description = "Tamanho da página.") int size,
        @Parameter(description = "Filtra por situação (ACTIVE/INACTIVE). Opcional.") StockItemStatus status,
        @Parameter(description = "Filtra por parte do nome. Opcional.") String name);

    @Operation(summary = "Lista insumos com estoque baixo",
        description = "Retorna os insumos cujo saldo está abaixo do mínimo, com o quanto falta e o sinal de ruptura.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Insumos em situação de estoque baixo.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Lista", value = StockItemOpenApiExamples.LOW_STOCK_LIST))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer KITCHEN, MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> listLowStock();

    @Operation(summary = "Busca um insumo por id",
        description = "Retorna os dados de um insumo a partir do seu identificador.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Insumo encontrado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Insumo", value = StockItemOpenApiExamples.SUCCESS_STOCK_ITEM))),
        @ApiResponse(responseCode = "404", description = "Insumo não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = StockItemOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer KITCHEN, MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> getById(
        @Parameter(description = "Identificador do insumo.") UUID id);

    @Operation(summary = "Atualiza um insumo",
        description = "Altera nome, unidade de medida e quantidade mínima. A unidade não pode mudar quando já há saldo.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Insumo atualizado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Atualizado", value = StockItemOpenApiExamples.SUCCESS_STOCK_ITEM))),
        @ApiResponse(responseCode = "404", description = "Insumo não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = StockItemOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "422", description = "Dados inválidos ou unidade travada por já haver saldo.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Validação", value = StockItemOpenApiExamples.PROBLEM_VALIDATION))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> update(
        @Parameter(description = "Identificador do insumo.") UUID id,
        UpdateStockItemRequest request);

    @Operation(summary = "Ativa um insumo",
        description = "Marca o insumo como ativo, voltando a aceitar movimentações.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Insumo ativado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Ativado", value = StockItemOpenApiExamples.SUCCESS_STOCK_ITEM))),
        @ApiResponse(responseCode = "404", description = "Insumo não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = StockItemOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> activate(
        @Parameter(description = "Identificador do insumo.") UUID id);

    @Operation(summary = "Inativa um insumo",
        description = "Marca o insumo como inativo. Insumos inativos não aceitam entrada/saída/ajuste manual.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Insumo inativado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Inativado", value = StockItemOpenApiExamples.SUCCESS_STOCK_ITEM))),
        @ApiResponse(responseCode = "404", description = "Insumo não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = StockItemOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> deactivate(
        @Parameter(description = "Identificador do insumo.") UUID id);

    @Operation(summary = "Registra uma movimentação",
        description = "Registra entrada, saída ou perda de um insumo. A quantidade deve ser positiva; "
            + "saída/perda recusam saldo negativo e o insumo precisa estar ativo.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Movimentação registrada.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Registrada", value = StockItemOpenApiExamples.SUCCESS_MOVEMENT))),
        @ApiResponse(responseCode = "404", description = "Insumo não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = StockItemOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "422",
            description = "Quantidade inválida, saldo insuficiente ou insumo inativo.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Regra de negócio", value = StockItemOpenApiExamples.PROBLEM_MOVEMENT))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> registerMovement(
        @Parameter(description = "Identificador do insumo.") UUID id,
        RegisterMovementRequest request);

    @Operation(summary = "Ajusta o saldo de um insumo",
        description = "Acerta o saldo do insumo para a quantidade apurada em inventário, gerando a movimentação "
            + "de ajuste correspondente. O insumo precisa estar ativo.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Ajuste registrado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Ajuste", value = StockItemOpenApiExamples.SUCCESS_MOVEMENT))),
        @ApiResponse(responseCode = "404", description = "Insumo não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = StockItemOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "422", description = "Quantidade inválida ou insumo inativo.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Regra de negócio", value = StockItemOpenApiExamples.PROBLEM_MOVEMENT))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> adjust(
        @Parameter(description = "Identificador do insumo.") UUID id,
        AdjustStockRequest request);

    @Operation(summary = "Lista movimentações de um insumo",
        description = "Histórico paginado das movimentações de um insumo, com filtro opcional por tipo e período.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Página de movimentações.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Página", value = StockItemOpenApiExamples.PAGE_MOVEMENTS))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer KITCHEN, MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> listMovements(
        @Parameter(description = "Identificador do insumo.") UUID id,
        @Parameter(description = "Página (base 0).") int page,
        @Parameter(description = "Tamanho da página.") int size,
        @Parameter(description = "Filtra por tipo (ENTRY/ISSUE/ADJUSTMENT/LOSS). Opcional.") MovementType type,
        @Parameter(description = "Início do período (ISO-8601). Opcional.") Instant from,
        @Parameter(description = "Fim do período (ISO-8601). Opcional.") Instant to);
}
