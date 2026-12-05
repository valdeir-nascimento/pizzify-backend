package com.pizzify.order.application.place;

import com.pizzify.order.application.common.OrderRefusals;
import com.pizzify.order.application.common.OrderResponse;
import com.pizzify.order.domain.aggregate.CustomerContact;
import com.pizzify.order.domain.aggregate.Order;
import com.pizzify.order.domain.aggregate.OrderItemDraft;
import com.pizzify.order.domain.enums.DeliveryType;
import com.pizzify.order.domain.enums.OrderErrorCodes;
import com.pizzify.order.domain.gateway.OrderPersistenceGateway;
import com.pizzify.order.domain.service.CustomerLookupService;
import com.pizzify.order.domain.service.ProductLookupService;
import com.pizzify.order.domain.service.ResolvedCustomer;
import com.pizzify.order.domain.service.ResolvedProduct;
import com.pizzify.order.domain.valueobject.DeliveryAddressSnapshot;
import com.pizzify.shared.application.Result;
import com.pizzify.shared.domain.validation.ErrorMessage;
import com.pizzify.shared.domain.validation.handler.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Registra um pedido. Resolve cliente ativo, cada produto disponível e o endereço (quando entrega)
 * sobre a ACL, acumulando toda recusa num único {@link Notification} (PLACE-001) — sem {@code
 * try/catch} de fluxo. Só monta o agregado quando as referências externas estão íntegras; o
 * {@code Order.place} então valida as regras estruturais (≥1 item, quantidade ≥1) e calcula o total.
 */
@Service
@RequiredArgsConstructor
public class PlaceOrderUseCaseImpl implements PlaceOrderUseCase {

    private final OrderPersistenceGateway orderPersistence;
    private final CustomerLookupService customerLookup;
    private final ProductLookupService productLookup;

    @Override
    @Transactional
    public Result<OrderResponse> execute(final PlaceOrderCommand command) {
        final Notification notification = Notification.create();

        final DeliveryType deliveryType = notification.validate(() -> DeliveryType.parse(command.deliveryType()));
        final ResolvedCustomer customer = notification.validate(() -> customerLookup.resolveActive(command.customerId()));
        final List<OrderItemDraft> drafts = resolveItems(command, notification);
        final DeliveryAddressSnapshot address = resolveAddress(command, deliveryType, customer, notification);

        if (notification.hasErrors()) {
            return Result.failure(OrderRefusals.from(notification));
        }

        final CustomerContact contact = new CustomerContact(customer.name(), customer.phone());
        final Order order = notification.validate(
            () -> Order.place(
                command.customerId(),
                contact,
                deliveryType,
                address,
                drafts
            )
        );

        if (notification.hasErrors()) {
            return Result.failure(OrderRefusals.from(notification));
        }

        orderPersistence.save(order);
        return Result.success(OrderResponse.from(order));
    }

    private List<OrderItemDraft> resolveItems(final PlaceOrderCommand command, final Notification notification) {
        final List<OrderItemDraft> drafts = new ArrayList<>();
        if (command.items() == null) {
            return drafts;
        }
        for (final PlaceOrderItemCommand item : command.items()) {
            final ResolvedProduct product = notification.validate(() -> productLookup.resolveAvailable(item.productId()));
            if (product != null) {
                drafts.add(new OrderItemDraft(item.productId(), product.name(), product.unitPrice(), item.quantity()));
            }
        }
        return drafts;
    }

    private DeliveryAddressSnapshot resolveAddress(
        final PlaceOrderCommand command,
        final DeliveryType deliveryType,
        final ResolvedCustomer customer,
        final Notification notification
    ) {
        if (deliveryType == DeliveryType.DELIVERY) {
            // Sem cliente resolvido não dá para verificar a posse; a recusa do cliente já foi registrada.
            if (customer == null) {
                return null;
            }
            return notification.validate(() -> customerLookup.requireOwnedAddress(customer, command.addressId()));
        }
        if (deliveryType == DeliveryType.PICKUP && command.addressId() != null) {
            notification.append(ErrorMessage.of(OrderErrorCodes.ORDER_ADDRESS_NOT_ALLOWED, "Pedido de retirada não admite endereço de entrega.", "addressId"));
        }
        return null;
    }
}
