package com.pizzify.delivery.presentation.delivery.openapi;

import com.pizzify.delivery.domain.enums.DeliveryStatus;
import com.pizzify.delivery.presentation.delivery.request.DispatchDeliveryRequest;
import com.pizzify.delivery.presentation.delivery.request.FailDeliveryRequest;
import com.pizzify.delivery.presentation.delivery.request.RegisterDeliveryRequest;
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
 * Documentação OpenAPI do {@code DeliveryController} (Princípio III: doc isolada do controller).
 * As anotações Swagger vivem aqui; o controller apenas implementa a interface e mantém os
 * mapeamentos Spring MVC. Textos em português; nomes técnicos em inglês (Princípio V).
 */
@Tag(name = "Entregas", description = "Despacho da entrega de um pedido pronto ao endereço do cliente (snapshot imutável, entregador e ciclo de status).")
@SecurityRequirement(name = "bearer-jwt")
public interface DeliveryControllerOpenApi {

    @Operation(summary = "Abre uma entrega",
        description = "Abre a entrega de um pedido pronto, com snapshot imutável do endereço e do contato do cliente. "
            + "Começa em AWAITING_DISPATCH. Apenas uma entrega por pedido.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Entrega aberta (AWAITING_DISPATCH).",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Aberta", value = DeliveryOpenApiExamples.SUCCESS_AWAITING))),
        @ApiResponse(responseCode = "422", description = "Pedido não está na fase de entrega.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Pedido fora da fase", value = DeliveryOpenApiExamples.PROBLEM_ORDER_PHASE))),
        @ApiResponse(responseCode = "409", description = "Já existe entrega para o pedido.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Conflito", value = DeliveryOpenApiExamples.PROBLEM_ALREADY_EXISTS))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer ENTREGADOR, GERENTE ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> register(RegisterDeliveryRequest request);

    @Operation(summary = "Lista entregas",
        description = "Lista paginada de entregas, opcionalmente filtrada por situação e/ou entregador.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Página de entregas.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Página", value = DeliveryOpenApiExamples.PAGE_DELIVERIES))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer ENTREGADOR, GERENTE ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> list(
        @Parameter(description = "Página (base 0).") int page,
        @Parameter(description = "Tamanho da página.") int size,
        @Parameter(description = "Filtra por situação (AWAITING_DISPATCH/EN_ROUTE/DELIVERED/FAILED). Opcional.") DeliveryStatus status,
        @Parameter(description = "Filtra pelo identificador do entregador. Opcional.") UUID courierId);

    @Operation(summary = "Busca uma entrega por id",
        description = "Retorna os dados de uma entrega a partir do seu identificador.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Entrega encontrada.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Entrega", value = DeliveryOpenApiExamples.SUCCESS_EN_ROUTE))),
        @ApiResponse(responseCode = "404", description = "Entrega não encontrada.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrada", value = DeliveryOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer ENTREGADOR, GERENTE ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> getById(
        @Parameter(description = "Identificador da entrega.") UUID id);

    @Operation(summary = "Busca a entrega de um pedido",
        description = "Retorna a entrega vinculada a um pedido a partir do identificador do pedido.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Entrega encontrada.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Entrega", value = DeliveryOpenApiExamples.SUCCESS_EN_ROUTE))),
        @ApiResponse(responseCode = "404", description = "Nenhuma entrega para o pedido.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrada", value = DeliveryOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer ENTREGADOR, GERENTE ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> getByOrder(
        @Parameter(description = "Identificador do pedido.") UUID orderId);

    @Operation(summary = "Despacha uma entrega",
        description = "Atribui um entregador e coloca a entrega EN_ROUTE. O entregador deve estar ativo. "
            + "Só é possível a partir de AWAITING_DISPATCH (ou de FAILED, para reespacho).")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Entrega despachada (EN_ROUTE).",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Despachada", value = DeliveryOpenApiExamples.SUCCESS_EN_ROUTE))),
        @ApiResponse(responseCode = "404", description = "Entrega não encontrada.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrada", value = DeliveryOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "422", description = "Entregador ausente ou inativo.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Entregador inativo", value = DeliveryOpenApiExamples.PROBLEM_COURIER_INACTIVE))),
        @ApiResponse(responseCode = "409", description = "Transição de situação inválida.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Transição inválida", value = DeliveryOpenApiExamples.PROBLEM_TRANSITION))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer ENTREGADOR, GERENTE ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> dispatch(
        @Parameter(description = "Identificador da entrega.") UUID id,
        DispatchDeliveryRequest request);

    @Operation(summary = "Confirma a entrega",
        description = "Marca a entrega como DELIVERED (situação terminal) e sinaliza o pedido via ACL. "
            + "Só é possível a partir de EN_ROUTE.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Entrega concluída (DELIVERED).",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Entregue", value = DeliveryOpenApiExamples.SUCCESS_DELIVERED))),
        @ApiResponse(responseCode = "404", description = "Entrega não encontrada.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrada", value = DeliveryOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "409", description = "Transição de situação inválida (não está EN_ROUTE).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Transição inválida", value = DeliveryOpenApiExamples.PROBLEM_TRANSITION))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer ENTREGADOR, GERENTE ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> deliver(
        @Parameter(description = "Identificador da entrega.") UUID id);

    @Operation(summary = "Marca uma entrega como falha",
        description = "Registra a falha da entrega (não-terminal: permite reespacho). O motivo é obrigatório. "
            + "Só é possível a partir de EN_ROUTE.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Entrega marcada como falha (FAILED).",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Falha", value = DeliveryOpenApiExamples.SUCCESS_FAILED))),
        @ApiResponse(responseCode = "404", description = "Entrega não encontrada.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrada", value = DeliveryOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "422", description = "Motivo da falha ausente.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem motivo", value = DeliveryOpenApiExamples.PROBLEM_FAIL_REASON))),
        @ApiResponse(responseCode = "409", description = "Transição de situação inválida (não está EN_ROUTE).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Transição inválida", value = DeliveryOpenApiExamples.PROBLEM_TRANSITION))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer ENTREGADOR, GERENTE ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> fail(
        @Parameter(description = "Identificador da entrega.") UUID id,
        FailDeliveryRequest request);
}
