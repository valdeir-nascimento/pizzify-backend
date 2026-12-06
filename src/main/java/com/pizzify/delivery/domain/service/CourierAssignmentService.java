package com.pizzify.delivery.domain.service;

import com.pizzify.delivery.domain.aggregate.Courier;
import com.pizzify.delivery.domain.aggregate.CourierId;
import com.pizzify.delivery.domain.enums.DeliveryErrorCodes;
import com.pizzify.delivery.domain.gateway.CourierPersistenceGateway;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

import java.util.UUID;

/**
 * Garante que só um entregador <b>ativo</b> seja atribuído a um despacho/reespacho (DEL-DISPATCH-001):
 * resolve o entregador e recusa quando inexistente ou inativo.
 */
public class CourierAssignmentService {

    private final CourierPersistenceGateway couriers;

    public CourierAssignmentService(final CourierPersistenceGateway couriers) {
        this.couriers = couriers;
    }

    /**
     * @throws DomainException quando o entregador não existe ({@code delivery.courier.not_found}) ou está
     *                         inativo ({@code delivery.courier.inactive}).
     */
    public Courier requireActiveCourier(final UUID courierId) {
        final Courier courier = couriers.findById(CourierId.of(courierId))
            .orElseThrow(() -> DomainException.with(ErrorMessage.of(
                DeliveryErrorCodes.DELIVERY_COURIER_NOT_FOUND, "Entregador não encontrado.", "courierId")));
        if (!courier.isActive()) {
            throw DomainException.with(ErrorMessage.of(
                DeliveryErrorCodes.DELIVERY_COURIER_INACTIVE, "Entregador está inativo.", "courierId"));
        }
        return courier;
    }
}
