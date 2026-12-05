package com.pizzify.order.domain.enums;

import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

import java.util.Locale;

/**
 * Forma de atendimento do pedido. Define o caminho de {@code advance()} e se há endereço de entrega:
 *
 * <ul>
 *   <li>{@code DELIVERY}: entrega em um endereço do cliente (endereço obrigatório).</li>
 *   <li>{@code PICKUP}: retirada no balcão (sem endereço).</li>
 * </ul>
 */
public enum DeliveryType {

    DELIVERY,
    PICKUP;

    /**
     * Converte o valor bruto recebido da borda em {@link DeliveryType}.
     *
     * @throws DomainException quando ausente, em branco ou desconhecido ({@code order.delivery_type.required}).
     */
    public static DeliveryType parse(final String raw) {
        if (raw == null || raw.isBlank()) {
            throw DomainException.with(ErrorMessage.of(
                OrderErrorCodes.ORDER_DELIVERY_TYPE_REQUIRED, "Tipo de entrega é obrigatório.", "deliveryType"));
        }
        try {
            return DeliveryType.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (final IllegalArgumentException ex) {
            throw DomainException.with(ErrorMessage.of(
                OrderErrorCodes.ORDER_DELIVERY_TYPE_REQUIRED, "Tipo de entrega inválido.", "deliveryType"));
        }
    }
}
