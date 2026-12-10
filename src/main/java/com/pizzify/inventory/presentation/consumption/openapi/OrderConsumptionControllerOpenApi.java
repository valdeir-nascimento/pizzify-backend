package com.pizzify.inventory.presentation.consumption.openapi;

import com.pizzify.inventory.presentation.consumption.request.RegisterConsumptionRequest;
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

@Tag(name = "Estoque — Baixa por pedido",
    description = "Baixa automática de insumos a partir dos itens de um pedido, aplicando as fichas técnicas.")
@SecurityRequirement(name = "bearer-jwt")
public interface OrderConsumptionControllerOpenApi {

    @Operation(summary = "Registra a baixa de insumos de um pedido",
        description = "Lê os itens do pedido, aplica as fichas técnicas e gera as saídas de estoque correspondentes "
            + "(reflete o consumo real, podendo deixar o saldo negativo). Uma única baixa por pedido; produtos sem "
            + "ficha são ignorados.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Baixa registrada.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Registrada", value = OrderConsumptionOpenApiExamples.SUCCESS_CONSUMPTION))),
        @ApiResponse(responseCode = "404", description = "Pedido não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Pedido inexistente", value = OrderConsumptionOpenApiExamples.PROBLEM_ORDER_NOT_FOUND))),
        @ApiResponse(responseCode = "409", description = "Baixa já registrada para o pedido.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Conflito", value = OrderConsumptionOpenApiExamples.PROBLEM_CONFLICT))),
        @ApiResponse(responseCode = "422", description = "Dados inválidos.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Validação", value = OrderConsumptionOpenApiExamples.PROBLEM_VALIDATION))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> register(RegisterConsumptionRequest request);

    @Operation(summary = "Busca a baixa de um pedido",
        description = "Retorna a baixa de insumos registrada para um pedido, com as linhas consumidas.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Baixa encontrada.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Baixa", value = OrderConsumptionOpenApiExamples.SUCCESS_CONSUMPTION))),
        @ApiResponse(responseCode = "404", description = "Baixa não encontrada para o pedido.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrada", value = OrderConsumptionOpenApiExamples.PROBLEM_CONSUMPTION_NOT_FOUND))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> getByOrder(
        @Parameter(description = "Identificador do pedido.") UUID orderId);
}
