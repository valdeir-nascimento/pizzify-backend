package com.pizzify.promotion.presentation.coupon.openapi;

import com.pizzify.promotion.domain.enums.CouponState;
import com.pizzify.promotion.domain.enums.CouponValidity;
import com.pizzify.promotion.presentation.coupon.request.ApplyCouponRequest;
import com.pizzify.promotion.presentation.coupon.request.CreateCouponRequest;
import com.pizzify.promotion.presentation.coupon.request.UpdateCouponRequest;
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

@Tag(name = "Cupons", description = "Gestão de cupons de desconto e sua aplicação a pedidos (contexto Promoções).")
@SecurityRequirement(name = "bearer-jwt")
public interface CouponControllerOpenApi {

    @Operation(summary = "Cria um cupom",
        description = "Registra um novo cupom de desconto. O código é obrigatório e deve ser único.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Cupom criado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Criado", value = CouponOpenApiExamples.SUCCESS_COUPON))),
        @ApiResponse(responseCode = "422", description = "Dados inválidos.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Validação", value = CouponOpenApiExamples.PROBLEM_VALIDATION))),
        @ApiResponse(responseCode = "409", description = "Código de cupom já existente.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Conflito", value = CouponOpenApiExamples.PROBLEM_CODE_ALREADY_EXISTS))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> create(CreateCouponRequest request);

    @Operation(summary = "Aplica um cupom a um pedido",
        description = "Valida e aplica um cupom ao pedido informado, registrando o desconto. "
            + "Um pedido só aceita um cupom; cupom inválido ou expirado é rejeitado.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cupom aplicado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Aplicado", value = CouponOpenApiExamples.SUCCESS_APPLY))),
        @ApiResponse(responseCode = "404", description = "Pedido não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Pedido inexistente", value = CouponOpenApiExamples.PROBLEM_ORDER_NOT_FOUND))),
        @ApiResponse(responseCode = "422", description = "Cupom inválido, inativo ou expirado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Cupom inelegível", value = CouponOpenApiExamples.PROBLEM_COUPON_INELIGIBLE))),
        @ApiResponse(responseCode = "409", description = "Pedido fora do status 'recebido' ou já com cupom aplicado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = {
                    @ExampleObject(name = "Pedido não recebido", value = CouponOpenApiExamples.PROBLEM_ORDER_NOT_RECEIVED),
                    @ExampleObject(name = "Já aplicado", value = CouponOpenApiExamples.PROBLEM_APPLICATION_DUPLICATE)
                })),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> apply(ApplyCouponRequest request);

    @Operation(summary = "Busca um cupom por id",
        description = "Retorna os dados de um cupom a partir do seu identificador.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cupom encontrado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Cupom", value = CouponOpenApiExamples.SUCCESS_COUPON))),
        @ApiResponse(responseCode = "404", description = "Cupom não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = CouponOpenApiExamples.PROBLEM_COUPON_NOT_FOUND))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> getById(
        @Parameter(description = "Identificador do cupom.") UUID id);

    @Operation(summary = "Busca um cupom por código",
        description = "Retorna os dados de um cupom a partir do seu código.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cupom encontrado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Cupom", value = CouponOpenApiExamples.SUCCESS_COUPON))),
        @ApiResponse(responseCode = "404", description = "Cupom não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = CouponOpenApiExamples.PROBLEM_COUPON_NOT_FOUND))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> getByCode(
        @Parameter(description = "Código do cupom.") String code);

    @Operation(summary = "Lista cupons",
        description = "Lista paginada de cupons, opcionalmente filtrada por estado e validade.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Página de cupons.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Página", value = CouponOpenApiExamples.PAGE_COUPONS))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> list(
        @Parameter(description = "Página (base 0).") int page,
        @Parameter(description = "Tamanho da página.") int size,
        @Parameter(description = "Filtra por estado (ACTIVE/INACTIVE). Opcional.") CouponState state,
        @Parameter(description = "Filtra por validade (CURRENT/EXPIRED/FUTURE). Opcional.") CouponValidity validity);

    @Operation(summary = "Atualiza um cupom",
        description = "Altera os dados de um cupom existente (descrição, desconto, validade, limites).")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cupom atualizado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Atualizado", value = CouponOpenApiExamples.SUCCESS_COUPON))),
        @ApiResponse(responseCode = "404", description = "Cupom não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = CouponOpenApiExamples.PROBLEM_COUPON_NOT_FOUND))),
        @ApiResponse(responseCode = "422", description = "Dados inválidos.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Validação", value = CouponOpenApiExamples.PROBLEM_VALIDATION))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> update(
        @Parameter(description = "Identificador do cupom.") UUID id,
        UpdateCouponRequest request);

    @Operation(summary = "Desativa um cupom",
        description = "Inativa o cupom, impedindo novas aplicações.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cupom desativado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Desativado", value = CouponOpenApiExamples.SUCCESS_COUPON))),
        @ApiResponse(responseCode = "404", description = "Cupom não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = CouponOpenApiExamples.PROBLEM_COUPON_NOT_FOUND))),
        @ApiResponse(responseCode = "409", description = "Cupom já está inativo.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Já inativo", value = CouponOpenApiExamples.PROBLEM_ALREADY_INACTIVE))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> deactivate(
        @Parameter(description = "Identificador do cupom.") UUID id);
}
