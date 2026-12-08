package com.pizzify.notification.domain.gateway;

import com.pizzify.notification.domain.gateway.view.DispatchResult;
import com.pizzify.notification.domain.gateway.view.NotificationMessage;

/**
 * Porta de <b>saída</b> para o provedor externo de mensageria (e-mail/SMS). Não é cross-context — espelha
 * o {@code customer → ViaCEP}. O adapter isola qualquer exceção técnica do provedor e a devolve como dado
 * ({@link DispatchResult#failed(String)}), nunca deixando a exceção vazar ao use case (NOT-SEND-001).
 */
public interface NotificationSenderGateway {

    DispatchResult dispatch(NotificationMessage message);
}
