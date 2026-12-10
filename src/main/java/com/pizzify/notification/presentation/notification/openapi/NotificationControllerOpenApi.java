package com.pizzify.notification.presentation.notification.openapi;

import com.pizzify.notification.domain.enums.NotificationChannel;
import com.pizzify.notification.domain.enums.NotificationEvent;
import com.pizzify.notification.domain.enums.NotificationStatus;
import com.pizzify.notification.presentation.notification.request.SendNotificationRequest;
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
import java.util.UUID;

@Tag(name = "Notificações",
    description = "Avisos ao cliente sobre eventos do pedido (e-mail/SMS), seu histórico e reenvio (contexto Notificações).")
@SecurityRequirement(name = "bearer-jwt")
public interface NotificationControllerOpenApi {

    @Operation(summary = "Envia uma notificação",
        description = "Monta e envia um aviso ao cliente sobre um evento do pedido pelo canal informado. "
            + "A falha de envio é registrada como dado (status FAILED), e ainda assim retorna 201. "
            + "Um aviso é único por (pedido, evento, canal).")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Notificação registrada (enviada ou com falha persistida).",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Registrada", value = NotificationOpenApiExamples.SUCCESS_NOTIFICATION))),
        @ApiResponse(responseCode = "404", description = "Pedido não encontrado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Pedido inexistente", value = NotificationOpenApiExamples.PROBLEM_ORDER_NOT_FOUND))),
        @ApiResponse(responseCode = "422", description = "Dados inválidos (ex.: cliente sem contato para o canal).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Validação", value = NotificationOpenApiExamples.PROBLEM_VALIDATION))),
        @ApiResponse(responseCode = "409", description = "Aviso duplicado para o mesmo pedido, evento e canal.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Duplicado", value = NotificationOpenApiExamples.PROBLEM_DUPLICATE))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer ATTENDANT, MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> send(SendNotificationRequest request);

    @Operation(summary = "Lista notificações",
        description = "Lista notificações. Quando 'orderId' é informado, retorna o histórico daquele pedido; "
            + "caso contrário, uma página filtrável por status, canal, evento e intervalo de datas.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Notificações encontradas.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Página", value = NotificationOpenApiExamples.PAGE_NOTIFICATIONS))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer ATTENDANT, MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> list(
        @Parameter(description = "Filtra pelo histórico de um pedido. Opcional; quando presente, ignora os demais filtros.") UUID orderId,
        @Parameter(description = "Página (base 0).") int page,
        @Parameter(description = "Tamanho da página.") int size,
        @Parameter(description = "Filtra por status (PENDING/SENT/FAILED). Opcional.") NotificationStatus status,
        @Parameter(description = "Filtra por canal (EMAIL/SMS). Opcional.") NotificationChannel channel,
        @Parameter(description = "Filtra por evento do pedido. Opcional.") NotificationEvent event,
        @Parameter(description = "Início do intervalo (ISO-8601). Opcional.") Instant from,
        @Parameter(description = "Fim do intervalo (ISO-8601). Opcional.") Instant to);

    @Operation(summary = "Busca uma notificação por id",
        description = "Retorna os dados de uma notificação a partir do seu identificador.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Notificação encontrada.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Notificação", value = NotificationOpenApiExamples.SUCCESS_NOTIFICATION))),
        @ApiResponse(responseCode = "404", description = "Notificação não encontrada.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrada", value = NotificationOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer ATTENDANT, MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> getById(
        @Parameter(description = "Identificador da notificação.") UUID id);

    @Operation(summary = "Reenvia uma notificação",
        description = "Faz nova tentativa de envio de uma notificação que falhou. "
            + "Notificações já enviadas (estado terminal) não podem ser reenviadas.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Reenvio efetuado.",
            content = @Content(mediaType = "application/json",
                examples = @ExampleObject(name = "Reenviada", value = NotificationOpenApiExamples.SUCCESS_NOTIFICATION))),
        @ApiResponse(responseCode = "404", description = "Notificação não encontrada.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Não encontrada", value = NotificationOpenApiExamples.PROBLEM_NOT_FOUND))),
        @ApiResponse(responseCode = "409", description = "Notificação já enviada (não reenviável).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Já enviada", value = NotificationOpenApiExamples.PROBLEM_ALREADY_SENT))),
        @ApiResponse(responseCode = "401", description = "Não autenticado.",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Sem token", value = OpenApiExamples.PROBLEM_UNAUTHORIZED))),
        @ApiResponse(responseCode = "403", description = "Sem permissão (requer ATTENDANT, MANAGER ou ADMIN).",
            content = @Content(mediaType = OpenApiExamples.PROBLEM_JSON,
                examples = @ExampleObject(name = "Proibido", value = OpenApiExamples.PROBLEM_FORBIDDEN)))
    })
    ResponseEntity<Object> retry(
        @Parameter(description = "Identificador da notificação.") UUID id);
}
