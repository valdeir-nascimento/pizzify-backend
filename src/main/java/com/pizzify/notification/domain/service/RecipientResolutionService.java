package com.pizzify.notification.domain.service;

import com.pizzify.notification.domain.enums.NotificationChannel;
import com.pizzify.notification.domain.enums.NotificationErrorCodes;
import com.pizzify.notification.domain.gateway.CustomerLookupGateway;
import com.pizzify.notification.domain.gateway.OrderLookupGateway;
import com.pizzify.notification.domain.gateway.view.CustomerContact;
import com.pizzify.notification.domain.gateway.view.OrderRef;
import com.pizzify.notification.domain.valueobject.Recipient;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

import java.util.UUID;

/**
 * Resolve, no envio do aviso, o destinatário na fronteira (NOT-SEND-001): o pedido deve existir (porta ACL
 * {@link OrderLookupGateway}) e o cliente associado deve existir ({@link CustomerLookupGateway}); o
 * endereço do canal (e-mail para {@code EMAIL}, telefone para {@code SMS}) deve estar presente. Devolve o
 * {@link Recipient} (snapshot) e o id do cliente, sem o domínio conhecer {@code order}/{@code customer}.
 */
public class RecipientResolutionService {

    private final OrderLookupGateway orderLookup;
    private final CustomerLookupGateway customerLookup;

    public RecipientResolutionService(final OrderLookupGateway orderLookup, final CustomerLookupGateway customerLookup) {
        this.orderLookup = orderLookup;
        this.customerLookup = customerLookup;
    }

    /**
     * @throws DomainException quando o pedido não existe ({@code notification.order.not_found}), o cliente
     *                         não existe ({@code notification.customer.not_found}) ou falta o contato do
     *                         canal ({@code notification.customer.contact.missing}).
     */
    public ResolvedRecipient resolve(final UUID orderId, final NotificationChannel channel) {
        final OrderRef order = orderLookup.find(orderId)
            .orElseThrow(() -> DomainException.with(ErrorMessage.of(
                NotificationErrorCodes.NOTIFICATION_ORDER_NOT_FOUND, "Pedido não encontrado.", "orderId")));

        final CustomerContact contact = customerLookup.find(order.customerId())
            .orElseThrow(() -> DomainException.with(ErrorMessage.of(
                NotificationErrorCodes.NOTIFICATION_CUSTOMER_NOT_FOUND, "Cliente não encontrado.", "customerId")));

        final String channelAddress = addressFor(channel, contact);
        if (channelAddress == null || channelAddress.isBlank()) {
            throw DomainException.with(ErrorMessage.of(
                NotificationErrorCodes.NOTIFICATION_CONTACT_MISSING,
                "O cliente não possui o contato necessário para o canal %s.".formatted(channel),
                "channel"));
        }

        return new ResolvedRecipient(order.customerId(), Recipient.of(contact.name(), channelAddress));
    }

    private String addressFor(final NotificationChannel channel, final CustomerContact contact) {
        return switch (channel) {
            case EMAIL -> contact.email();
            case SMS -> contact.phone();
        };
    }
}
