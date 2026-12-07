package com.pizzify.notification.domain.valueobject;

import com.pizzify.notification.domain.enums.NotificationErrorCodes;
import com.pizzify.shared.domain.common.ValueObject;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

import java.util.Objects;

/**
 * Destinatário do aviso: nome do cliente e o endereço do canal (e-mail ou telefone, conforme o
 * {@link com.pizzify.notification.domain.enums.NotificationChannel}). É um <b>snapshot</b> imutável,
 * copiado no envio — se o contato do cliente mudar depois, o aviso já enviado conserva o endereço real
 * para quem foi. Igualdade por valor.
 */
public final class Recipient extends ValueObject {

    private final String name;
    private final String channelAddress;

    private Recipient(final String name, final String channelAddress) {
        this.name = name;
        this.channelAddress = channelAddress;
    }

    /**
     * @throws DomainException quando o nome ou o endereço do canal estão vazios
     *                         ({@code notification.recipient.invalid}).
     */
    public static Recipient of(final String name, final String channelAddress) {
        if (name == null || name.isBlank()) {
            throw DomainException.with(ErrorMessage.of(
                NotificationErrorCodes.NOTIFICATION_RECIPIENT_INVALID,
                "O nome do destinatário é obrigatório.",
                "recipient"));
        }
        if (channelAddress == null || channelAddress.isBlank()) {
            throw DomainException.with(ErrorMessage.of(
                NotificationErrorCodes.NOTIFICATION_RECIPIENT_INVALID,
                "O endereço do canal do destinatário é obrigatório.",
                "recipient"));
        }
        return new Recipient(name.trim(), channelAddress.trim());
    }

    public String getName() {
        return name;
    }

    public String getChannelAddress() {
        return channelAddress;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final Recipient other = (Recipient) o;
        return name.equals(other.name) && channelAddress.equals(other.channelAddress);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, channelAddress);
    }
}
