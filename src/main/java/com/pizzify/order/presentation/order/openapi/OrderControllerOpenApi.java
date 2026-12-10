package com.pizzify.order.presentation.order.openapi;

import com.pizzify.order.domain.enums.OrderStatus;
import com.pizzify.order.presentation.order.request.PlaceOrderRequest;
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

@Tag(name = "Pedidos", description = "Gestão de pedidos: criação, consulta e avanço do ciclo de vida.")
@SecurityRequirement(name = "bearer-jwt")
public interface OrderControllerOpenApi {

    @Operation(summary = "Registra um pedido",
        description = "Cria um novo pedido com os itens informados. Para entrega (DELIVERY) o endereço é "
            + "obrigatório; os dados de cliente, produtos e preços são capturados em snapshot no momento da criação.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Pedido criado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Criado", value = OrderOpenApiExamples.SUCCESS_ORDER))),
        @ApiResponse(responseCode = "422", description = "Dados inválidos ou regra de negócio violada "
            + "(cliente/endereço/produto inválido, item sem quantidade).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Validação", value = OrderOpenApiExamples.PROBLEM_VALIDATION))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer CUSTOMER, ATTENDANT, MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> place(PlaceOrderRequest request);

    @Operation(summary = "Busca um pedido por id",
        description = "Retorna os dados completos de um pedido a partir do seu identificador.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pedido encontrado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Pedido", value = OrderOpenApiExamples.SUCCESS_ORDER))),
        @ApiResponse(responseCode = "404", description = "Pedido não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = OrderOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer CUSTOMER, ATTENDANT, MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> getById(
        @Parameter(description = "Identificador do pedido.") UUID id);

    @Operation(summary = "Lista pedidos",
        description = "Lista paginada de pedidos, opcionalmente filtrada por cliente e/ou situação.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Página de pedidos.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Página", value = OrderOpenApiExamples.PAGE_ORDERS))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer CUSTOMER, ATTENDANT, MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> list(
        @Parameter(description = "Página (base 0).") int page,
        @Parameter(description = "Tamanho da página.") int size,
        @Parameter(description = "Filtra pelo cliente. Opcional.") UUID customerId,
        @Parameter(description = "Filtra por situação do pedido. Opcional.") OrderStatus status);

    @Operation(summary = "Avança o status do pedido",
        description = "Promove o pedido para a próxima etapa do ciclo de vida (p. ex. RECEIVED → PREPARING). "
            + "O caminho depende do tipo de entrega. Pedido em estado terminal (DELIVERED/CANCELLED) não avança.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Status avançado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Avançado", value = OrderOpenApiExamples.SUCCESS_ORDER))),
        @ApiResponse(responseCode = "404", description = "Pedido não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = OrderOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "409", description = "Transição de status inválida (pedido em estado terminal "
            + "ou etapa incompatível).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Transição inválida", value = OrderOpenApiExamples.PROBLEM_TRANSITION_INVALID))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer ATTENDANT, MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> advance(
        @Parameter(description = "Identificador do pedido.") UUID id);

    @Operation(summary = "Cancela o pedido",
        description = "Cancela o pedido. Permitido apenas a partir de RECEIVED ou PREPARING; estados posteriores "
            + "ou terminais recusam o cancelamento.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pedido cancelado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Cancelado", value = OrderOpenApiExamples.SUCCESS_ORDER))),
        @ApiResponse(responseCode = "404", description = "Pedido não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = OrderOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "409", description = "Pedido não pode ser cancelado neste estado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Cancelamento não permitido", value = OrderOpenApiExamples.PROBLEM_CANCEL_NOT_ALLOWED))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer ATTENDANT, MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> cancel(
        @Parameter(description = "Identificador do pedido.") UUID id);
}
