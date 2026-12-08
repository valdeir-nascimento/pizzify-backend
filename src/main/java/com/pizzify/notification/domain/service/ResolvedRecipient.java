package com.pizzify.notification.domain.service;

import com.pizzify.notification.domain.valueobject.Recipient;

import java.util.UUID;

/**
 * Resultado da resolução do destinatário na fronteira: o cliente associado ao pedido e o destinatário
 * (nome + endereço do canal) a gravar como snapshot no aviso.
 *
 * @param customerId cliente associado ao pedido
 * @param recipient  destinatário resolvido (snapshot)
 */
public record ResolvedRecipient(UUID customerId, Recipient recipient) {
}
