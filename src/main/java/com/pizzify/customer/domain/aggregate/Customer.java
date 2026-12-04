package com.pizzify.customer.domain.aggregate;

import com.pizzify.customer.domain.enums.CustomerErrorCodes;
import com.pizzify.customer.domain.enums.CustomerStatus;
import com.pizzify.customer.domain.validator.CustomerValidator;
import com.pizzify.customer.domain.valueobject.DeliveryAddressData;
import com.pizzify.customer.domain.valueobject.Email;
import com.pizzify.customer.domain.valueobject.Phone;
import com.pizzify.shared.domain.common.AggregateRoot;
import com.pizzify.shared.domain.exception.DomainException;
import com.pizzify.shared.domain.exception.NotificationException;
import com.pizzify.shared.domain.validation.ErrorMessage;
import com.pizzify.shared.domain.validation.ValidationHandler;
import com.pizzify.shared.domain.validation.handler.Notification;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class Customer extends AggregateRoot<CustomerId> {

    private String name;
    private Email email;
    private Phone phone;
    private CustomerStatus status;
    private final List<DeliveryAddress> addresses;
    private final Instant createdAt;
    private Instant updatedAt;

    /**
     * Indica se o agregado acabou de ser criado nesta operação e ainda não foi persistido. Permite ao
     * repositório inserir sem um SELECT prévio; não é um dado de negócio e não é persistido.
     */
    private final boolean isNew;

    private Customer(
        final CustomerId id,
        final String name,
        final Email email,
        final Phone phone,
        final CustomerStatus status,
        final List<DeliveryAddress> addresses,
        final Instant createdAt,
        final Instant updatedAt,
        final boolean isNew
    ) {
        super(id);
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.status = status;
        this.addresses = addresses;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.isNew = isNew;
    }

    /**
     * Cria um cliente ativo e válido a partir dos dados brutos.
     *
     * @throws DomainException quando algum campo é inválido; as violações de todos os campos vêm na
     *                         recusa, acumuladas num único {@link Notification}.
     */
    public static Customer create(
        final String name,
        final String rawEmail,
        final String rawPhone,
        final List<DeliveryAddressData> addressData
    ) {
        final Notification notification = Notification.create();
        final Email email = notification.validate(() -> Email.of(rawEmail));
        final Phone phone = notification.validate(() -> Phone.of(rawPhone));
        final List<DeliveryAddress> addresses = buildAddresses(addressData, notification);
        markFirstAsDefault(addresses);

        final Instant now = Instant.now();

        final Customer customer = new Customer(
            CustomerId.newId(),
            trimmed(name),
            email,
            phone,
            CustomerStatus.ACTIVE,
            addresses,
            now,
            now,
            true
        );

        customer.validate(notification);
        throwIfInvalid(notification);
        return customer;
    }

    public static Customer reconstitute(
        final CustomerId id,
        final String name,
        final Email email,
        final Phone phone,
        final CustomerStatus status,
        final List<DeliveryAddress> addresses,
        final Instant createdAt,
        final Instant updatedAt
    ) {
        return new Customer(id, name, email, phone, status, new ArrayList<>(addresses), createdAt, updatedAt, false);
    }

    /**
     * Atualiza os dados de cadastro do cliente (nome, e-mail, telefone) a partir dos dados brutos.
     *
     * <p>A gestão de endereços deixou de pertencer à atualização do cadastro (FR-016): ela passa a ser
     * feita exclusivamente pelas operações de endereço ({@link #addAddress}, {@link #updateAddress},
     * {@link #removeAddress}, {@link #setDefaultAddress}). A coleção de endereços existente é preservada.
     *
     * @throws DomainException quando algum campo é inválido.
     */
    public void update(
        final String name,
        final String rawEmail,
        final String rawPhone
    ) {
        final Notification notification = Notification.create();
        final Email newEmail = notification.validate(() -> Email.of(rawEmail));
        final Phone newPhone = notification.validate(() -> Phone.of(rawPhone));

        // Aplica o estado novo antes de validar a invariante do agregado; em caso de recusa, a
        // instância é descartada pelo caso de uso (nunca é persistida).
        this.name = trimmed(name);
        this.email = newEmail;
        this.phone = newPhone;
        this.updatedAt = Instant.now();

        validate(notification);
        throwIfInvalid(notification);
    }

    /**
     * Adiciona um endereço de entrega ao cliente. O primeiro endereço de um cliente nasce padrão
     * (FR-009).
     *
     * @throws DomainException quando o cliente está inativo ou o endereço é inválido
     */
    public DeliveryAddress addAddress(final DeliveryAddressData data) {
        ensureActive();
        final DeliveryAddress address = DeliveryAddress.of(data);
        if (this.addresses.isEmpty()) {
            address.markAsDefault();
        }
        this.addresses.add(address);
        this.updatedAt = Instant.now();
        return address;
    }

    /**
     * Atualiza os dados de um endereço existente preservando o seu identificador (FR-002/FR-005) e o
     * seu indicador de padrão; não afeta os demais endereços.
     *
     * @throws DomainException quando o cliente está inativo, o endereço não existe ou é inválido
     */
    public DeliveryAddress updateAddress(final AddressId addressId, final DeliveryAddressData data) {
        ensureActive();
        final int index = indexOf(addressId);
        if (index < 0) {
            throw addressNotFound();
        }
        final DeliveryAddress current = this.addresses.get(index);
        final DeliveryAddress updated = DeliveryAddress.of(addressId, data, current.isDefault());
        this.addresses.set(index, updated);
        this.updatedAt = Instant.now();
        return updated;
    }

    /**
     * Remove um endereço do cliente, mantendo a invariante de ao menos um endereço (FR-007). Ao remover
     * o padrão havendo outros, promove outro endereço a padrão (FR-011).
     *
     * @throws DomainException quando o cliente está inativo, o endereço não existe ou é o único
     */
    public void removeAddress(final AddressId addressId) {
        ensureActive();
        final int index = indexOf(addressId);
        if (index < 0) {
            throw addressNotFound();
        }
        if (this.addresses.size() == 1) {
            throw DomainException.with(ErrorMessage.of(
                CustomerErrorCodes.ADDRESS_LAST_REMAINING, "Não é possível remover o único endereço do cliente."));
        }
        final DeliveryAddress removed = this.addresses.remove(index);
        if (removed.isDefault()) {
            this.addresses.get(0).markAsDefault();
        }
        this.updatedAt = Instant.now();
    }

    /**
     * Define o endereço padrão do cliente: marca o alvo e desmarca o anterior, garantindo exatamente um
     * padrão (FR-008/FR-010). Idempotente quando o alvo já é o padrão.
     *
     * @throws DomainException quando o cliente está inativo ou o endereço não existe
     */
    public DeliveryAddress setDefaultAddress(final AddressId addressId) {
        ensureActive();
        final int index = indexOf(addressId);
        if (index < 0) {
            throw addressNotFound();
        }
        for (final DeliveryAddress address : this.addresses) {
            if (address.getId().equals(addressId)) {
                address.markAsDefault();
            } else {
                address.unmarkAsDefault();
            }
        }
        this.updatedAt = Instant.now();
        return this.addresses.get(index);
    }

    /**
     * Desativa o cliente (remoção lógica).
     *
     * @throws DomainException quando o cliente já está inativo.
     */
    public void deactivate() {
        if (this.status == CustomerStatus.INACTIVE) {
            throw DomainException.with(ErrorMessage.of(CustomerErrorCodes.ALREADY_INACTIVE, "Cliente já está inativo."));
        }
        this.status = CustomerStatus.INACTIVE;
        this.updatedAt = Instant.now();
    }

    @Override
    public void validate(final ValidationHandler handler) {
        new CustomerValidator(this, handler).validate();
    }

    private static List<DeliveryAddress> buildAddresses(
        final List<DeliveryAddressData> addressData,
        final Notification notification
    ) {
        if (addressData == null) {
            return new ArrayList<>();
        }
        final List<DeliveryAddress> built = new ArrayList<>();

        for (final DeliveryAddressData data : addressData) {
            final DeliveryAddress address = notification.validate(() -> DeliveryAddress.of(data));
            if (address != null) {
                built.add(address);
            }
        }
        return built;
    }

    private static void markFirstAsDefault(final List<DeliveryAddress> addresses) {
        if (!addresses.isEmpty()) {
            addresses.get(0).markAsDefault();
        }
    }

    private void ensureActive() {
        if (this.status != CustomerStatus.ACTIVE) {
            throw DomainException.with(ErrorMessage.of(
                CustomerErrorCodes.INACTIVE, "Cliente inativo; operação de endereço não permitida."));
        }
    }

    private int indexOf(final AddressId addressId) {
        for (int i = 0; i < this.addresses.size(); i++) {
            if (this.addresses.get(i).getId().equals(addressId)) {
                return i;
            }
        }
        return -1;
    }

    private static DomainException addressNotFound() {
        return DomainException.with(ErrorMessage.of(
            CustomerErrorCodes.ADDRESS_NOT_FOUND, "Endereço não encontrado."));
    }

    private static void throwIfInvalid(final Notification notification) {
        if (notification.hasErrors()) {
            throw NotificationException.with(notification.getErrors());
        }
    }

    private static String trimmed(final String value) {
        return value == null ? null : value.trim();
    }

    public String getName() {
        return name;
    }

    public Email getEmail() {
        return email;
    }

    public Phone getPhone() {
        return phone;
    }

    public CustomerStatus getStatus() {
        return status;
    }

    public List<DeliveryAddress> getAddresses() {
        return Collections.unmodifiableList(addresses);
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
