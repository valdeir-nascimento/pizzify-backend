package com.pizzify.notification.infrastructure.integration.messaging;

import com.pizzify.notification.domain.gateway.NotificationSenderGateway;
import com.pizzify.notification.domain.gateway.view.DispatchResult;
import com.pizzify.notification.domain.gateway.view.NotificationMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Adapter de saída (stub) para o provedor externo de mensageria: por ora apenas registra o envio em log e
 * devolve {@link DispatchResult#sent()}. Isola qualquer exceção técnica e a converte em
 * {@link DispatchResult#failed(String)} — nenhuma exceção vaza ao use case. Espelha o
 * adapter de integração {@code customer → ViaCEP}. Substituível por um provedor real (SMTP/SMS) sem tocar o
 * domínio nem a aplicação.
 */
@Component
public class LoggingNotificationSenderAdapter implements NotificationSenderGateway {

    private static final Logger log = LoggerFactory.getLogger(LoggingNotificationSenderAdapter.class);

    @Override
    public DispatchResult dispatch(final NotificationMessage message) {
        try {
            log.info("Enviando aviso via {} para {}: {}",
                message.channel(), message.recipient().getChannelAddress(), message.content());
            return DispatchResult.sent();
        } catch (final RuntimeException ex) {
            log.warn("Falha ao enviar o aviso pelo provedor externo: {}", ex.getClass().getSimpleName());
            return DispatchResult.failed("Provedor de mensageria indisponível: " + ex.getClass().getSimpleName());
        }
    }
}
