package com.pizzify.identity.presentation.account.openapi;

import com.pizzify.identity.domain.enums.AccountStatus;
import com.pizzify.identity.domain.enums.Role;
import com.pizzify.identity.presentation.account.request.ProvisionAccountRequest;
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

@Tag(name = "Contas", description = "Administração das contas de acesso (provisionamento pela equipe; somente ADMIN).")
@SecurityRequirement(name = "bearer-jwt")
public interface AccountControllerOpenApi {

    @Operation(summary = "Provisiona uma conta",
        description = "Cria uma conta de equipe/administração com um ou mais papéis. "
            + "O identificador de login é único. A senha nunca é devolvida.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Conta provisionada.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Criada", value = AccountOpenApiExamples.SUCCESS_ACCOUNT))),
        @ApiResponse(responseCode = "422", description = "Dados inválidos (campo obrigatório ausente ou papel inválido).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = {
                    @ExampleObject(name = "Validação", value = AccountOpenApiExamples.PROBLEM_VALIDATION),
                    @ExampleObject(name = "Papel inválido", value = AccountOpenApiExamples.PROBLEM_ROLE_INVALID)
                })),
        @ApiResponse(responseCode = "409", description = "Identificador de login já utilizado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Login em uso", value = AccountOpenApiExamples.PROBLEM_LOGIN_DUPLICATE))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> provision(ProvisionAccountRequest request);

    @Operation(summary = "Lista contas",
        description = "Lista paginada de contas, opcionalmente filtrada por papel e/ou situação.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Página de contas.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Página", value = AccountOpenApiExamples.PAGE_ACCOUNTS))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> list(
        @Parameter(description = "Página (base 0).") int page,
        @Parameter(description = "Tamanho da página.") int size,
        @Parameter(description = "Filtra por papel (CUSTOMER/ATTENDANT/KITCHEN/DELIVERY/MANAGER/ADMIN). Opcional.") Role role,
        @Parameter(description = "Filtra por situação (ACTIVE/INACTIVE). Opcional.") AccountStatus status);

    @Operation(summary = "Busca uma conta por id",
        description = "Retorna os dados de uma conta a partir do seu identificador. A senha nunca é devolvida.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Conta encontrada.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Conta", value = AccountOpenApiExamples.SUCCESS_ACCOUNT))),
        @ApiResponse(responseCode = "404", description = "Conta não encontrada.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrada", value = AccountOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> getById(
        @Parameter(description = "Identificador da conta.") UUID id);

    @Operation(summary = "Desativa uma conta",
        description = "Inativa a conta (deixa de autenticar). Reversível pela reativação.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Conta desativada.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Desativada", value = AccountOpenApiExamples.SUCCESS_ACCOUNT_INACTIVE))),
        @ApiResponse(responseCode = "404", description = "Conta não encontrada.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrada", value = AccountOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "422", description = "Transição de situação inválida (ex.: conta já inativa).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Transição inválida", value = AccountOpenApiExamples.PROBLEM_INVALID_TRANSITION))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> deactivate(
        @Parameter(description = "Identificador da conta.") UUID id);

    @Operation(summary = "Reativa uma conta",
        description = "Volta a conta para a situação ativa (volta a autenticar).")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Conta reativada.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Reativada", value = AccountOpenApiExamples.SUCCESS_ACCOUNT))),
        @ApiResponse(responseCode = "404", description = "Conta não encontrada.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrada", value = AccountOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "422", description = "Transição de situação inválida (ex.: conta já ativa).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Transição inválida", value = AccountOpenApiExamples.PROBLEM_INVALID_TRANSITION))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> reactivate(
        @Parameter(description = "Identificador da conta.") UUID id);
}
