package com.pizzify.notification.domain.service;

import com.pizzify.notification.domain.enums.NotificationChannel;
import com.pizzify.notification.domain.enums.NotificationErrorCodes;
import com.pizzify.notification.domain.enums.NotificationEvent;
import com.pizzify.notification.domain.gateway.NotificationPersistenceGateway;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

import java.util.UUID;

/**
 * Garante a invariante "no máximo um aviso por {@code (pedido, evento, canal)}" (NOT-IDEMP-001) no envio:
 * recusa quando já existe aviso para a combinação. Rede de segurança adicional é o índice único
 * {@code ux_notification_order_event_channel}.
 */
public class NotificationUniquenessService {

    private final NotificationPersistenceGateway persistence;

    public NotificationUniquenessService(final NotificationPersistenceGateway persistence) {
        this.persistence = persistence;
    }

    /**
     * @throws DomainException quando já existe aviso para a combinação ({@code notification.duplicate}).
     */
    public void requireNotNotified(final UUID orderId, final NotificationEvent event, final NotificationChannel channel) {
        if (persistence.existsForOrderEventChannel(orderId, event, channel)) {
            throw DomainException.with(ErrorMessage.of(
                NotificationErrorCodes.NOTIFICATION_DUPLICATE,
                "Já existe aviso para este pedido, evento e canal.",
                "orderId"));
        }
    }
}
