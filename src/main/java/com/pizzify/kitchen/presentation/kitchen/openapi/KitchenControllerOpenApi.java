package com.pizzify.kitchen.presentation.kitchen.openapi;

import com.pizzify.kitchen.domain.enums.ProductionStatus;
import com.pizzify.kitchen.presentation.kitchen.request.OpenKitchenTicketRequest;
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

@Tag(name = "Cozinha", description = "Produção da cozinha: comandas (tickets) e seu ciclo na fila de preparo.")
@SecurityRequirement(name = "bearer-jwt")
public interface KitchenControllerOpenApi {

    @Operation(summary = "Abre uma comanda",
        description = "Envia um pedido para a cozinha, criando a comanda (ticket) com snapshot dos itens. "
            + "Uma comanda por pedido; o pedido precisa estar em situação compatível com o preparo.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Comanda aberta.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Aberta", value = KitchenOpenApiExamples.SUCCESS_TICKET))),
        @ApiResponse(responseCode = "422", description = "Dados inválidos ou regra de negócio violada "
            + "(pedido inexistente ou em estado incompatível).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Validação", value = KitchenOpenApiExamples.PROBLEM_VALIDATION))),
        @ApiResponse(responseCode = "409", description = "Já existe uma comanda para este pedido.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Conflito", value = KitchenOpenApiExamples.PROBLEM_ALREADY_EXISTS))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer KITCHEN, MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> open(OpenKitchenTicketRequest request);

    @Operation(summary = "Lista a fila de produção",
        description = "Lista paginada de comandas, opcionalmente filtrada por situação de produção.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Página de comandas.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Página", value = KitchenOpenApiExamples.PAGE_TICKETS))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer KITCHEN, ATTENDANT, MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> queue(
        @Parameter(description = "Página (base 0).") int page,
        @Parameter(description = "Tamanho da página.") int size,
        @Parameter(description = "Filtra por situação de produção (QUEUED/IN_PROGRESS/READY/CANCELLED). Opcional.")
        ProductionStatus status);

    @Operation(summary = "Busca uma comanda por id",
        description = "Retorna os dados de uma comanda a partir do seu identificador.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Comanda encontrada.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Comanda", value = KitchenOpenApiExamples.SUCCESS_TICKET))),
        @ApiResponse(responseCode = "404", description = "Comanda não encontrada.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrada", value = KitchenOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer KITCHEN, ATTENDANT, MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> getById(
        @Parameter(description = "Identificador da comanda.") UUID id);

    @Operation(summary = "Busca a comanda de um pedido",
        description = "Retorna a comanda vinculada a um pedido a partir do identificador do pedido.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Comanda encontrada.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Comanda", value = KitchenOpenApiExamples.SUCCESS_TICKET))),
        @ApiResponse(responseCode = "404", description = "Comanda não encontrada para o pedido.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrada", value = KitchenOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer KITCHEN, ATTENDANT, MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> getByOrder(
        @Parameter(description = "Identificador do pedido.") UUID orderId);

    @Operation(summary = "Inicia o preparo",
        description = "Avança a comanda de QUEUED para IN_PROGRESS. Recusado se a comanda não estiver na fila.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Preparo iniciado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Em produção", value = KitchenOpenApiExamples.SUCCESS_TICKET))),
        @ApiResponse(responseCode = "404", description = "Comanda não encontrada.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrada", value = KitchenOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "409", description = "Transição de produção inválida (comanda não está na fila).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Transição inválida", value = KitchenOpenApiExamples.PROBLEM_TRANSITION_INVALID))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer KITCHEN, MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> start(
        @Parameter(description = "Identificador da comanda.") UUID id);

    @Operation(summary = "Marca a comanda como pronta",
        description = "Avança a comanda de IN_PROGRESS para READY e sinaliza o pedido (via ACL) a progredir. "
            + "Recusado se a comanda não estiver em produção.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Comanda pronta.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Pronta", value = KitchenOpenApiExamples.SUCCESS_TICKET))),
        @ApiResponse(responseCode = "404", description = "Comanda não encontrada.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrada", value = KitchenOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "409", description = "Transição de produção inválida (comanda não está em produção).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Transição inválida", value = KitchenOpenApiExamples.PROBLEM_TRANSITION_INVALID))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer KITCHEN, MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> ready(
        @Parameter(description = "Identificador da comanda.") UUID id);

    @Operation(summary = "Cancela a comanda",
        description = "Cancela a comanda. Permitido apenas a partir de QUEUED ou IN_PROGRESS; estados terminais "
            + "(READY/CANCELLED) recusam o cancelamento.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Comanda cancelada.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Cancelada", value = KitchenOpenApiExamples.SUCCESS_TICKET))),
        @ApiResponse(responseCode = "404", description = "Comanda não encontrada.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrada", value = KitchenOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "409", description = "Comanda não pode ser cancelada neste estado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Cancelamento não permitido", value = KitchenOpenApiExamples.PROBLEM_CANCEL_NOT_ALLOWED))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer KITCHEN, MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> cancel(
        @Parameter(description = "Identificador da comanda.") UUID id);
}
