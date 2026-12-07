package com.pizzify.notification.application.send;

import com.pizzify.notification.application.common.NotificationRefusals;
import com.pizzify.notification.application.common.NotificationResponse;
import com.pizzify.notification.domain.gateway.NotificationPersistenceGateway;
import com.pizzify.notification.domain.gateway.NotificationSenderGateway;
import com.pizzify.notification.domain.gateway.view.DispatchResult;
import com.pizzify.notification.domain.gateway.view.NotificationMessage;
import com.pizzify.notification.domain.gateway.view.OrderRef;
import com.pizzify.notification.domain.service.NotificationMessageFactory;
import com.pizzify.notification.domain.service.NotificationUniquenessService;
import com.pizzify.notification.domain.service.RecipientResolutionService;
import com.pizzify.notification.domain.service.ResolvedRecipient;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Solicita o envio de um aviso para um pedido/evento/canal. Verifica a unicidade da combinação, resolve o
 * destinatário na fronteira (pedido + cliente, sobre a ACL), monta o conteúdo, cria o aviso, tenta
 * entregá-lo pela porta de saída e registra o resultado ({@code SENT}/{@code FAILED}).
 *
 * <p>É <b>ortogonal</b>: não escreve/sinaliza {@code order}/{@code customer} (NOT-ORTH-001). A falha de
 * envio vem como <b>dado</b> ({@link DispatchResult}) — <b>sem {@code try/catch}</b> de fluxo: o aviso é
 * persistido {@code FAILED} (retentável) e a operação <b>retorna sucesso</b> (NOT-SEND-001). As recusas do
 * domínio são absorvidas pelo {@link Notification} e traduzidas por {@link NotificationRefusals}.
 */
@Service
@RequiredArgsConstructor
public class SendNotificationUseCaseImpl implements SendNotificationUseCase {

    private final NotificationPersistenceGateway persistence;
    private final NotificationUniquenessService uniqueness;
    private final RecipientResolutionService recipientResolution;
    private final NotificationMessageFactory messageFactory;
    private final NotificationSenderGateway sender;

    @Override
    @Transactional
    public Result<NotificationResponse> execute(final SendNotificationCommand command) {
        final UUID orderId = command.orderId();
        final Notification notification = Notification.create();

        notification.validate(() -> {
            uniqueness.requireNotNotified(orderId, command.event(), command.channel());
            return orderId;
        });
        if (notification.hasErrors()) {
            return Result.failure(NotificationRefusals.from(notification));
        }

        final ResolvedRecipient resolved =
            notification.validate(() -> recipientResolution.resolve(orderId, command.channel()));
        if (notification.hasErrors()) {
            return Result.failure(NotificationRefusals.from(notification));
        }

        final String content = messageFactory.build(command.event(), new OrderRef(orderId, resolved.customerId()));

        final com.pizzify.notification.domain.aggregate.Notification aviso =
            notification.validate(() -> com.pizzify.notification.domain.aggregate.Notification.create(
                orderId, resolved.customerId(), resolved.recipient(), command.channel(), command.event(), content));
        if (notification.hasErrors()) {
            return Result.failure(NotificationRefusals.from(notification));
        }

        final DispatchResult dispatch =
            sender.dispatch(new NotificationMessage(command.channel(), resolved.recipient(), content));
        if (dispatch.isSent()) {
            aviso.markSent();
        } else {
            aviso.markFailed(dispatch.reason());
        }

        persistence.save(aviso);
        return Result.success(NotificationResponse.from(aviso));
    }
}
