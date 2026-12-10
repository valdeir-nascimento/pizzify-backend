package com.pizzify.customer.presentation.customer.openapi;

import com.pizzify.customer.presentation.customer.request.CreateCustomerRequest;
import com.pizzify.customer.presentation.customer.request.UpdateCustomerRequest;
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

@Tag(name = "Clientes", description = "Cadastro e gestão dos clientes da pizzaria.")
@SecurityRequirement(name = "bearer-jwt")
public interface CustomerControllerOpenApi {

    @Operation(summary = "Cria um cliente",
        description = "Registra um novo cliente com ao menos um endereço de entrega. "
            + "Nome, e-mail e telefone são obrigatórios e o e-mail deve ser único.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Cliente criado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Criado", value = CustomerOpenApiExamples.SUCCESS_CUSTOMER))),
        @ApiResponse(responseCode = "409", description = "E-mail já cadastrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Conflito", value = CustomerOpenApiExamples.PROBLEM_EMAIL_DUPLICATED))),
        @ApiResponse(responseCode = "422", description = "Dados inválidos.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Validação", value = CustomerOpenApiExamples.PROBLEM_VALIDATION))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão para a operação.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> create(CreateCustomerRequest request);

    @Operation(summary = "Busca um cliente por id",
        description = "Retorna os dados de um cliente, incluindo seus endereços de entrega.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cliente encontrado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Cliente", value = CustomerOpenApiExamples.SUCCESS_CUSTOMER))),
        @ApiResponse(responseCode = "404", description = "Cliente não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = CustomerOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão para a operação.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> getById(
        @Parameter(description = "Identificador do cliente.") UUID id);

    @Operation(summary = "Lista clientes",
        description = "Lista paginada de clientes cadastrados.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Página de clientes.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Página", value = CustomerOpenApiExamples.PAGE_CUSTOMERS))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão para a operação.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> list(
        @Parameter(description = "Página (base 0).") int page,
        @Parameter(description = "Tamanho da página.") int size);

    @Operation(summary = "Atualiza um cliente",
        description = "Altera nome, e-mail e telefone do cliente. A gestão de endereços é feita "
            + "pelas operações de endereço, não por aqui.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cliente atualizado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Atualizado", value = CustomerOpenApiExamples.SUCCESS_CUSTOMER))),
        @ApiResponse(responseCode = "404", description = "Cliente não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = CustomerOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "409", description = "E-mail já cadastrado para outro cliente.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Conflito", value = CustomerOpenApiExamples.PROBLEM_EMAIL_DUPLICATED))),
        @ApiResponse(responseCode = "422", description = "Dados inválidos.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Validação", value = CustomerOpenApiExamples.PROBLEM_VALIDATION))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão para a operação.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> update(
        @Parameter(description = "Identificador do cliente.") UUID id,
        UpdateCustomerRequest request);

    @Operation(summary = "Desativa um cliente",
        description = "Inativa o cliente (soft delete). O cliente deixa de estar ativo, mas o histórico é preservado.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Cliente desativado."),
        @ApiResponse(responseCode = "404", description = "Cliente não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = CustomerOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "409", description = "Cliente já está inativo.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Conflito", value = CustomerOpenApiExamples.PROBLEM_ALREADY_INACTIVE))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão para a operação.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> deactivate(
        @Parameter(description = "Identificador do cliente.") UUID id);
}
