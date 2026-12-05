package com.pizzify.order.domain.aggregate;

import com.pizzify.order.domain.enums.DeliveryType;
import com.pizzify.order.domain.enums.OrderErrorCodes;
import com.pizzify.order.domain.enums.OrderStatus;
import com.pizzify.order.domain.validator.OrderValidator;
import com.pizzify.order.domain.valueobject.DeliveryAddressSnapshot;
import com.pizzify.order.domain.valueobject.Money;
import com.pizzify.shared.domain.common.AggregateRoot;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.exception.NotificationException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import com.pizzify.shared.domain.validation.ValidationHandler;
import com.pizzify.shared.domain.validation.handler.Notification;

import java.time.Instant;
import java.util.*;

public final class Order extends AggregateRoot<OrderId> {

    private final UUID customerId;
    private final String customerName;
    private final String customerPhone;
    private final DeliveryType deliveryType;
    private final DeliveryAddressSnapshot deliveryAddress;
    private final List<OrderItem> items;
    private final Money total;
    private OrderStatus status;
    private final Instant createdAt;
    private Instant updatedAt;

    /**
     * Indica que o agregado nasceu nesta operação e ainda não foi persistido (não é dado de negócio).
     */
    private final boolean isNew;

    private Order(
        final OrderId id,
        final UUID customerId,
        final String customerName,
        final String customerPhone,
        final DeliveryType deliveryType,
        final DeliveryAddressSnapshot deliveryAddress,
        final List<OrderItem> items,
        final Money total,
        final OrderStatus status,
        final Instant createdAt,
        final Instant updatedAt,
        final boolean isNew
    ) {
        super(id);
        this.customerId = customerId;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.deliveryType = deliveryType;
        this.deliveryAddress = deliveryAddress;
        this.items = items;
        this.total = total;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.isNew = isNew;
    }

    /**
     * Registra um pedido {@code RECEIVED} válido: consolida os itens por {@code productId} (somando
     * quantidades), calcula subtotais e total, e valida (≥1 item, quantidade ≥1, coerência
     * tipo×endereço), acumulando as violações num único {@link Notification}.
     *
     * @throws DomainException quando o pedido é inválido.
     */
    public static Order place(
        final UUID customerId,
        final CustomerContact contact,
        final DeliveryType deliveryType,
        final DeliveryAddressSnapshot deliveryAddress,
        final List<OrderItemDraft> itemDrafts
    ) {
        final List<OrderItem> consolidated = consolidate(itemDrafts);
        final Money total = consolidated.stream()
            .map(OrderItem::getSubtotal)
            .reduce(Money.zero(), Money::add);
        final Instant now = Instant.now();

        final Order order = new Order(
            OrderId.newId(),
            customerId,
            contact == null ? null : contact.name(),
            contact == null ? null : contact.phone(),
            deliveryType,
            deliveryAddress,
            consolidated,
            total,
            OrderStatus.RECEIVED,
            now,
            now,
            true
        );

        final Notification notification = Notification.create();
        order.validate(notification);
        if (notification.hasErrors()) {
            throw NotificationException.with(notification.getErrors());
        }
        return order;
    }

    public static Order reconstitute(
        final OrderId id,
        final UUID customerId,
        final String customerName,
        final String customerPhone,
        final DeliveryType deliveryType,
        final DeliveryAddressSnapshot deliveryAddress,
        final List<OrderItem> items,
        final Money total,
        final OrderStatus status,
        final Instant createdAt,
        final Instant updatedAt
    ) {
        return new Order(
            id, customerId, customerName, customerPhone, deliveryType, deliveryAddress,
            Collections.unmodifiableList(new ArrayList<>(items)), total, status, createdAt, updatedAt, false);
    }

    /**
     * Avança uma etapa pelo caminho do {@link DeliveryType}.
     *
     * @throws DomainException quando o pedido já está em estado terminal ({@code order.transition.invalid}).
     */
    public void advance() {
        if (status.isTerminal()) {
            throw DomainException.with(ErrorMessage.of(
                OrderErrorCodes.ORDER_TRANSITION_INVALID, "Pedido em estado terminal não pode avançar."));
        }
        this.status = switch (status) {
            case RECEIVED -> OrderStatus.PREPARING;
            case PREPARING -> deliveryType == DeliveryType.DELIVERY
                ? OrderStatus.OUT_FOR_DELIVERY
                : OrderStatus.READY_FOR_PICKUP;
            case OUT_FOR_DELIVERY, READY_FOR_PICKUP -> OrderStatus.DELIVERED;
            default -> throw DomainException.with(ErrorMessage.of(
                OrderErrorCodes.ORDER_TRANSITION_INVALID, "Transição de status inválida."));
        };
        this.updatedAt = Instant.now();
    }

    /**
     * Cancela o pedido, permitido só em {@code RECEIVED} ou {@code PREPARING}.
     *
     * @throws DomainException fora da janela de cancelamento ({@code order.cancel.not_allowed}).
     */
    public void cancel() {
        if (status != OrderStatus.RECEIVED && status != OrderStatus.PREPARING) {
            throw DomainException.with(ErrorMessage.of(
                OrderErrorCodes.ORDER_CANCEL_NOT_ALLOWED, "Pedido não pode ser cancelado neste estado."));
        }
        this.status = OrderStatus.CANCELLED;
        this.updatedAt = Instant.now();
    }

    @Override
    public void validate(final ValidationHandler handler) {
        new OrderValidator(this, handler).validate();
    }

    private static List<OrderItem> consolidate(final List<OrderItemDraft> drafts) {
        if (drafts == null || drafts.isEmpty()) {
            return List.of();
        }
        final Map<UUID, OrderItemDraft> merged = new LinkedHashMap<>();
        for (final OrderItemDraft draft : drafts) {
            merged.merge(draft.productId(), draft, (current, next) -> new OrderItemDraft(
                current.productId(), current.productName(), current.unitPrice(), current.quantity() + next.quantity()));
        }
        final List<OrderItem> items = merged.values().stream()
            .map(d -> OrderItem.of(d.productId(), d.productName(), d.unitPrice(), d.quantity()))
            .toList();
        return Collections.unmodifiableList(items);
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public DeliveryType getDeliveryType() {
        return deliveryType;
    }

    public DeliveryAddressSnapshot getDeliveryAddress() {
        return deliveryAddress;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public Money getTotal() {
        return total;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public boolean isNew() {
        return isNew;
    }

    @Override
    public boolean equals(final Object o) {
        return super.equals(o);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }
}
