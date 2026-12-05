package com.pizzify.order.domain.service;

import com.pizzify.order.domain.enums.OrderErrorCodes;
import com.pizzify.order.domain.gateway.CustomerLookupGateway;
import com.pizzify.order.domain.gateway.view.AddressView;
import com.pizzify.order.domain.gateway.view.CustomerView;
import com.pizzify.order.domain.valueobject.DeliveryAddressSnapshot;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.validation.ErrorMessage;

import java.util.UUID;

/**
 * Resolve, no registro do pedido, o cliente (deve existir e estar ativo) e o endereço de entrega
 * escolhido (deve pertencer ao cliente), sobre a porta ACL — sem o domínio conhecer o contexto de
 * Clientes.
 */
public class CustomerLookupService {

    private final CustomerLookupGateway customerLookup;

    public CustomerLookupService(final CustomerLookupGateway customerLookup) {
        this.customerLookup = customerLookup;
    }

    /**
     * Resolve um cliente existente e ativo.
     *
     * @throws DomainException quando o id falta ({@code order.customer.required}) ou o cliente não
     *                         existe/está inativo ({@code order.customer.invalid}).
     */
    public ResolvedCustomer resolveActive(final UUID customerId) {
        if (customerId == null) {
            throw DomainException.with(ErrorMessage.of(
                OrderErrorCodes.ORDER_CUSTOMER_REQUIRED, "Cliente é obrigatório.", "customerId"));
        }
        final CustomerView view = customerLookup.find(customerId)
            .filter(CustomerView::active)
            .orElseThrow(() -> DomainException.with(ErrorMessage.of(
                OrderErrorCodes.ORDER_CUSTOMER_INVALID, "Cliente inexistente ou inativo.", "customerId")));
        return new ResolvedCustomer(view.name(), view.phone(), view.addresses());
    }

    /**
     * Garante que o endereço escolhido pertence ao cliente e devolve o snapshot.
     *
     * @throws DomainException quando o endereço falta ({@code order.address.required}) ou não pertence
     *                         ao cliente ({@code order.address.invalid}).
     */
    public DeliveryAddressSnapshot requireOwnedAddress(final ResolvedCustomer customer, final UUID addressId) {
        if (addressId == null) {
            throw DomainException.with(ErrorMessage.of(
                OrderErrorCodes.ORDER_ADDRESS_REQUIRED, "Pedido de entrega exige um endereço.", "addressId"));
        }
        final AddressView address = customer.addresses().stream()
            .filter(candidate -> addressId.equals(candidate.id()))
            .findFirst()
            .orElseThrow(() -> DomainException.with(ErrorMessage.of(
                OrderErrorCodes.ORDER_ADDRESS_INVALID, "Endereço não pertence ao cliente.", "addressId")));
        return DeliveryAddressSnapshot.of(address);
    }
}
