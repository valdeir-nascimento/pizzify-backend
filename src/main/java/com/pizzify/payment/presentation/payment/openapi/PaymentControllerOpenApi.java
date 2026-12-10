package com.pizzify.payment.presentation.payment.openapi;

import com.pizzify.payment.domain.enums.PaymentMethod;
import com.pizzify.payment.domain.enums.PaymentStatus;
import com.pizzify.payment.presentation.payment.request.FailPaymentRequest;
import com.pizzify.payment.presentation.payment.request.RefundPaymentRequest;
import com.pizzify.payment.presentation.payment.request.RegisterPaymentRequest;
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

@Tag(name = "Pagamentos", description = "Registro e liquidação do pagamento de um pedido (valor líquido, formas dinheiro/cartão/pix, estorno).")
@SecurityRequirement(name = "bearer-jwt")
public interface PaymentControllerOpenApi {

    @Operation(summary = "Registra um pagamento",
        description = "Abre o pagamento de um pedido com o valor líquido (total do pedido menos cupom) e a forma escolhida. "
            + "Começa em PENDING. Apenas um pagamento por pedido.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Pagamento registrado (PENDING).",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Registrado", value = PaymentOpenApiExamples.SUCCESS_PENDING))),
        @ApiResponse(responseCode = "422", description = "Dados inválidos ou pedido não elegível a pagamento.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = {
                    @ExampleObject(name = "Validação", value = PaymentOpenApiExamples.PROBLEM_VALIDATION),
                    @ExampleObject(name = "Pedido cancelado", value = PaymentOpenApiExamples.PROBLEM_ORDER)
                })),
        @ApiResponse(responseCode = "409", description = "Já existe pagamento para o pedido.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Conflito", value = PaymentOpenApiExamples.PROBLEM_ALREADY_EXISTS))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer ATENDENTE, GERENTE ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> register(RegisterPaymentRequest request);

    @Operation(summary = "Lista pagamentos",
        description = "Lista paginada de pagamentos, opcionalmente filtrada por situação e/ou forma de pagamento.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Página de pagamentos.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Página", value = PaymentOpenApiExamples.PAGE_PAYMENTS))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer ATENDENTE, GERENTE ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> list(
        @Parameter(description = "Página (base 0).") int page,
        @Parameter(description = "Tamanho da página.") int size,
        @Parameter(description = "Filtra por situação (PENDING/PAID/FAILED/REFUNDED). Opcional.") PaymentStatus status,
        @Parameter(description = "Filtra por forma de pagamento (CASH/CARD/PIX). Opcional.") PaymentMethod method);

    @Operation(summary = "Busca um pagamento por id",
        description = "Retorna os dados de um pagamento a partir do seu identificador.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pagamento encontrado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Pagamento", value = PaymentOpenApiExamples.SUCCESS_PAID))),
        @ApiResponse(responseCode = "404", description = "Pagamento não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = PaymentOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer ATENDENTE, GERENTE ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> getById(
        @Parameter(description = "Identificador do pagamento.") UUID id);

    @Operation(summary = "Busca o pagamento de um pedido",
        description = "Retorna o pagamento vinculado a um pedido a partir do identificador do pedido.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pagamento encontrado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Pagamento", value = PaymentOpenApiExamples.SUCCESS_PAID))),
        @ApiResponse(responseCode = "404", description = "Nenhum pagamento para o pedido.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = PaymentOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer ATENDENTE, GERENTE ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> getByOrder(
        @Parameter(description = "Identificador do pedido.") UUID orderId);

    @Operation(summary = "Confirma (liquida) um pagamento",
        description = "Marca o pagamento como PAID. Só é possível a partir de PENDING.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pagamento liquidado (PAID).",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Pago", value = PaymentOpenApiExamples.SUCCESS_PAID))),
        @ApiResponse(responseCode = "404", description = "Pagamento não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = PaymentOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "409", description = "Transição de situação inválida (não está PENDING).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Transição inválida", value = PaymentOpenApiExamples.PROBLEM_TRANSITION))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer ATENDENTE, GERENTE ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> confirm(
        @Parameter(description = "Identificador do pagamento.") UUID id);

    @Operation(summary = "Marca um pagamento como falho",
        description = "Registra a falha do pagamento (não-terminal: permite retentativa). O motivo é obrigatório. "
            + "Só é possível a partir de PENDING.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pagamento marcado como falho (FAILED).",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Falho", value = PaymentOpenApiExamples.SUCCESS_FAILED))),
        @ApiResponse(responseCode = "404", description = "Pagamento não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = PaymentOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "422", description = "Motivo da falha ausente.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem motivo", value = PaymentOpenApiExamples.PROBLEM_FAIL_REASON))),
        @ApiResponse(responseCode = "409", description = "Transição de situação inválida (não está PENDING).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Transição inválida", value = PaymentOpenApiExamples.PROBLEM_TRANSITION))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer ATENDENTE, GERENTE ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> fail(
        @Parameter(description = "Identificador do pagamento.") UUID id,
        FailPaymentRequest request);

    @Operation(summary = "Retenta um pagamento falho",
        description = "Volta o pagamento para PENDING para nova tentativa. Só é possível a partir de FAILED.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pagamento retornado para PENDING.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Pendente", value = PaymentOpenApiExamples.SUCCESS_PENDING))),
        @ApiResponse(responseCode = "404", description = "Pagamento não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = PaymentOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "409", description = "Transição de situação inválida (não está FAILED).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Transição inválida", value = PaymentOpenApiExamples.PROBLEM_TRANSITION))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer ATENDENTE, GERENTE ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> retry(
        @Parameter(description = "Identificador do pagamento.") UUID id);

    @Operation(summary = "Estorna um pagamento",
        description = "Estorna o pagamento (situação terminal REFUNDED). O motivo é obrigatório. "
            + "Só é possível a partir de PAID.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Pagamento estornado (REFUNDED).",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Estornado", value = PaymentOpenApiExamples.SUCCESS_REFUNDED))),
        @ApiResponse(responseCode = "404", description = "Pagamento não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = PaymentOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "422", description = "Motivo do estorno ausente.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem motivo", value = PaymentOpenApiExamples.PROBLEM_REFUND_REASON))),
        @ApiResponse(responseCode = "409", description = "Transição de situação inválida (não está PAID).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Transição inválida", value = PaymentOpenApiExamples.PROBLEM_TRANSITION))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer ATENDENTE, GERENTE ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> refund(
        @Parameter(description = "Identificador do pagamento.") UUID id,
        RefundPaymentRequest request);
}
