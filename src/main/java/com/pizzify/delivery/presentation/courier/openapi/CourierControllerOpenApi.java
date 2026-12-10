package com.pizzify.delivery.presentation.courier.openapi;

import com.pizzify.delivery.presentation.courier.request.RegisterCourierRequest;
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

@Tag(name = "Entregadores", description = "Cadastro dos entregadores disponíveis para despachar as entregas.")
@SecurityRequirement(name = "bearer-jwt")
public interface CourierControllerOpenApi {

    @Operation(summary = "Cadastra um entregador",
        description = "Registra um novo entregador. Nome e telefone são obrigatórios. Começa ativo.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Entregador cadastrado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Cadastrado", value = CourierOpenApiExamples.SUCCESS_COURIER))),
        @ApiResponse(responseCode = "422", description = "Dados inválidos.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Validação", value = CourierOpenApiExamples.PROBLEM_VALIDATION))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer GERENTE ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> register(RegisterCourierRequest request);

    @Operation(summary = "Lista entregadores",
        description = "Lista paginada dos entregadores cadastrados.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Página de entregadores.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Página", value = CourierOpenApiExamples.PAGE_COURIERS))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer GERENTE ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> list(
        @Parameter(description = "Página (base 0).") int page,
        @Parameter(description = "Tamanho da página.") int size);

    @Operation(summary = "Busca um entregador por id",
        description = "Retorna os dados de um entregador a partir do seu identificador.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Entregador encontrado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Entregador", value = CourierOpenApiExamples.SUCCESS_COURIER))),
        @ApiResponse(responseCode = "404", description = "Entregador não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = CourierOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer GERENTE ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> getById(
        @Parameter(description = "Identificador do entregador.") UUID id);

    @Operation(summary = "Inativa um entregador",
        description = "Inativa o entregador, deixando-o indisponível para novos despachos.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Entregador inativado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Inativado", value = CourierOpenApiExamples.SUCCESS_COURIER_INACTIVE))),
        @ApiResponse(responseCode = "404", description = "Entregador não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = CourierOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer GERENTE ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> deactivate(
        @Parameter(description = "Identificador do entregador.") UUID id);
}
