package com.pizzify.reporting.presentation.report.openapi;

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

@Tag(name = "Relatórios",
    description = "Relatórios gerenciais por período: vendas, produtos, cupons e produção da cozinha (contexto Relatórios, somente leitura).")
@SecurityRequirement(name = "bearer-jwt")
public interface ReportControllerOpenApi {

    @Operation(summary = "Relatório de vendas",
        description = "Faturamento bruto, descontos, faturamento líquido, número de pedidos e ticket médio no período.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Relatório de vendas.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Vendas", value = ReportOpenApiExamples.SUCCESS_SALES))),
        @ApiResponse(responseCode = "422", description = "Período inválido.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Período inválido", value = ReportOpenApiExamples.PROBLEM_INVALID_PERIOD))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> sales(
        @Parameter(description = "Início do período (ISO-8601). Opcional.") Instant from,
        @Parameter(description = "Fim do período (ISO-8601). Opcional.") Instant to);

    @Operation(summary = "Produtos mais vendidos",
        description = "Ranking de produtos por quantidade ou faturamento no período, limitado por 'limit'.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Ranking de produtos.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Produtos", value = ReportOpenApiExamples.SUCCESS_TOP_PRODUCTS))),
        @ApiResponse(responseCode = "422", description = "Período inválido.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Período inválido", value = ReportOpenApiExamples.PROBLEM_INVALID_PERIOD))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> topProducts(
        @Parameter(description = "Início do período (ISO-8601). Opcional.") Instant from,
        @Parameter(description = "Fim do período (ISO-8601). Opcional.") Instant to,
        @Parameter(description = "Critério de ordenação: 'quantity' (padrão) ou 'revenue'.") String sortBy,
        @Parameter(description = "Quantidade máxima de itens no ranking. Opcional.") Integer limit);

    @Operation(summary = "Uso de cupons",
        description = "Total de pedidos com cupom, desconto total e detalhamento por cupom no período.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Relatório de uso de cupons.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Cupons", value = ReportOpenApiExamples.SUCCESS_COUPON_USAGE))),
        @ApiResponse(responseCode = "422", description = "Período inválido.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Período inválido", value = ReportOpenApiExamples.PROBLEM_INVALID_PERIOD))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> couponUsage(
        @Parameter(description = "Início do período (ISO-8601). Opcional.") Instant from,
        @Parameter(description = "Fim do período (ISO-8601). Opcional.") Instant to);

    @Operation(summary = "Produção da cozinha",
        description = "Contagem de comandas por situação (na fila, em produção, prontas, canceladas) e tempo médio de produção no período.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Relatório de produção da cozinha.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Cozinha", value = ReportOpenApiExamples.SUCCESS_KITCHEN_PRODUCTION))),
        @ApiResponse(responseCode = "422", description = "Período inválido.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Período inválido", value = ReportOpenApiExamples.PROBLEM_INVALID_PERIOD))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> kitchenProduction(
        @Parameter(description = "Início do período (ISO-8601). Opcional.") Instant from,
        @Parameter(description = "Fim do período (ISO-8601). Opcional.") Instant to);
}
