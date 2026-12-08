package com.pizzify.notification.application.retry;

import com.pizzify.notification.application.common.NotificationRefusals;
import com.pizzify.notification.application.common.NotificationResponse;
import com.pizzify.notification.domain.aggregate.Notification;
import com.pizzify.notification.domain.aggregate.NotificationId;
import com.pizzify.notification.domain.gateway.NotificationPersistenceGateway;
import com.pizzify.notification.domain.gateway.NotificationSenderGateway;
import com.pizzify.notification.domain.gateway.view.DispatchResult;
import com.pizzify.notification.domain.gateway.view.NotificationMessage;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Retenta o envio de um aviso que falhou, reaproveitando o <b>mesmo</b> registro (destinatário/canal/
 * conteúdo em snapshot). {@code SENT} é terminal ({@code notification.already_sent}); sucesso → {@code SENT},
 * nova falha → {@code FAILED}, sempre incrementando as tentativas. A falha de envio vem como dado — <b>sem
 * {@code try/catch}</b> de fluxo (NOT-SEND-001).
 */
@Service
@RequiredArgsConstructor
public class RetryNotificationUseCaseImpl implements RetryNotificationUseCase {

    private final NotificationPersistenceGateway persistence;
    private final NotificationSenderGateway sender;

    @Override
    @Transactional
    public Result<NotificationResponse> execute(final RetryNotificationCommand command) {
        return persistence.findById(NotificationId.of(command.id()))
            .map(this::retry)
            .orElseGet(() -> Result.failure(NotificationRefusals.notificationNotFound()));
    }

    private Result<NotificationResponse> retry(final Notification notification) {
        final com.pizzify.shared.domain.validation.handler.Notification handler =
            com.pizzify.shared.domain.validation.handler.Notification.create();
        handler.validate(() -> {
            notification.ensureRetryable();
            return notification;
        });
        if (handler.hasErrors()) {
            return Result.failure(NotificationRefusals.from(handler));
        }

        final DispatchResult dispatch = sender.dispatch(new NotificationMessage(
            notification.getChannel(), notification.getRecipient(), notification.getContent()));
        if (dispatch.isSent()) {
            notification.markSent();
        } else {
            notification.markFailed(dispatch.reason());
        }

        persistence.save(notification);
        return Result.success(NotificationResponse.from(notification));
    }
}
