package com.pizzify.customer.presentation.address.openapi;

import com.pizzify.customer.presentation.customer.request.AddressRequest;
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

@Tag(name = "Endereços do cliente", description = "Gestão dos endereços de entrega de um cliente.")
@SecurityRequirement(name = "bearer-jwt")
public interface CustomerAddressControllerOpenApi {

    @Operation(summary = "Adiciona um endereço",
        description = "Inclui um novo endereço de entrega para o cliente.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Endereço adicionado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Criado", value = CustomerAddressOpenApiExamples.SUCCESS_ADDRESS))),
        @ApiResponse(responseCode = "404", description = "Cliente não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Cliente inexistente", value = CustomerAddressOpenApiExamples.PROBLEM_CUSTOMER_NOT_FOUND))),
        @ApiResponse(responseCode = "422", description = "Dados inválidos.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Validação", value = CustomerAddressOpenApiExamples.PROBLEM_VALIDATION))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão para a operação.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> add(
        @Parameter(description = "Identificador do cliente.") UUID customerId,
        AddressRequest request);

    @Operation(summary = "Lista endereços",
        description = "Lista os endereços de entrega de um cliente.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Endereços do cliente.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Endereços", value = CustomerAddressOpenApiExamples.SUCCESS_ADDRESS_LIST))),
        @ApiResponse(responseCode = "404", description = "Cliente não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Cliente inexistente", value = CustomerAddressOpenApiExamples.PROBLEM_CUSTOMER_NOT_FOUND))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão para a operação.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> list(
        @Parameter(description = "Identificador do cliente.") UUID customerId);

    @Operation(summary = "Busca um endereço",
        description = "Retorna um endereço específico de um cliente.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Endereço encontrado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Endereço", value = CustomerAddressOpenApiExamples.SUCCESS_ADDRESS))),
        @ApiResponse(responseCode = "404", description = "Cliente ou endereço não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = CustomerAddressOpenApiExamples.PROBLEM_ADDRESS_NOT_FOUND))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão para a operação.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> get(
        @Parameter(description = "Identificador do cliente.") UUID customerId,
        @Parameter(description = "Identificador do endereço.") UUID addressId);

    @Operation(summary = "Atualiza um endereço",
        description = "Altera os dados de um endereço de entrega do cliente.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Endereço atualizado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Atualizado", value = CustomerAddressOpenApiExamples.SUCCESS_ADDRESS))),
        @ApiResponse(responseCode = "404", description = "Cliente ou endereço não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = CustomerAddressOpenApiExamples.PROBLEM_ADDRESS_NOT_FOUND))),
        @ApiResponse(responseCode = "422", description = "Dados inválidos.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Validação", value = CustomerAddressOpenApiExamples.PROBLEM_VALIDATION))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão para a operação.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> update(
        @Parameter(description = "Identificador do cliente.") UUID customerId,
        @Parameter(description = "Identificador do endereço.") UUID addressId,
        AddressRequest request);

    @Operation(summary = "Remove um endereço",
        description = "Exclui um endereço de entrega. Não é possível remover o único endereço restante do cliente.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Endereço removido."),
        @ApiResponse(responseCode = "404", description = "Cliente ou endereço não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = CustomerAddressOpenApiExamples.PROBLEM_ADDRESS_NOT_FOUND))),
        @ApiResponse(responseCode = "409", description = "Não é possível remover o único endereço do cliente.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Último endereço", value = CustomerAddressOpenApiExamples.PROBLEM_LAST_REMAINING))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão para a operação.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> remove(
        @Parameter(description = "Identificador do cliente.") UUID customerId,
        @Parameter(description = "Identificador do endereço.") UUID addressId);

    @Operation(summary = "Define o endereço padrão",
        description = "Marca um endereço como padrão de entrega do cliente. O endereço padrão anterior deixa de sê-lo.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Endereço padrão definido.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Padrão", value = CustomerAddressOpenApiExamples.SUCCESS_ADDRESS))),
        @ApiResponse(responseCode = "404", description = "Cliente ou endereço não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = CustomerAddressOpenApiExamples.PROBLEM_ADDRESS_NOT_FOUND))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão para a operação.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> setDefault(
        @Parameter(description = "Identificador do cliente.") UUID customerId,
        @Parameter(description = "Identificador do endereço.") UUID addressId);
}
