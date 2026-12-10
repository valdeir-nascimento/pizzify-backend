package com.pizzify.customer.presentation.address.openapi;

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

@Tag(name = "Consulta de CEP",
    description = "Autopreenchimento de endereço por CEP (integração com o ViaCEP via ACL). "
        + "Não retorna número nem complemento, que são informados manualmente.")
@SecurityRequirement(name = "bearer-jwt")
public interface CepLookupControllerOpenApi {

    @Operation(summary = "Consulta endereço por CEP",
        description = "Busca o endereço correspondente a um CEP para pré-preenchimento do cadastro. "
            + "Caso o serviço externo esteja indisponível, retorna 503 e o endereço deve ser preenchido manualmente.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Endereço encontrado para o CEP.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Encontrado", value = CepLookupOpenApiExamples.SUCCESS_CEP))),
        @ApiResponse(responseCode = "404", description = "CEP não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrado", value = CepLookupOpenApiExamples.PROBLEM_CEP_NOT_FOUND))),
        @ApiResponse(responseCode = "422", description = "CEP em formato inválido.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "CEP inválido", value = CepLookupOpenApiExamples.PROBLEM_INVALID_CEP))),
        @ApiResponse(responseCode = "503", description = "Serviço de consulta de CEP (ViaCEP) indisponível ou expirado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Indisponível", value = CepLookupOpenApiExamples.PROBLEM_UNAVAILABLE))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED)))
    })
    ResponseEntity<Object> lookup(
        @Parameter(description = "CEP a consultar (8 dígitos, com ou sem hífen).") String cep);
}
