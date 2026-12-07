package com.pizzify.payment.infrastructure.persistence.adapter;

import com.pizzify.payment.domain.aggregate.Payment;
import com.pizzify.payment.domain.aggregate.PaymentId;
import com.pizzify.payment.domain.gateway.PaymentPersistenceGateway;
import com.pizzify.payment.infrastructure.persistence.entity.PaymentJpaEntity;
import com.pizzify.payment.infrastructure.persistence.mapper.PaymentPersistenceMapper;
import com.pizzify.payment.infrastructure.persistence.repository.PaymentJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Lado de <b>escrita/persistência</b> do agregado {@link Payment}: implementa {@link PaymentPersistenceGateway}
 * (gravar e localizar por id/pedido, checar existência). O {@code save} faz load-then-apply-or-create, deixando
 * o JPA decidir insert/update, sem flag {@code isNew} no domínio. Segregado da leitura paginada
 * ({@code PaymentQueryAdapter}) por responsabilidade (ISP/CQRS), espelhando {@code CustomerPersistenceAdapter}.
 */
@Repository
@RequiredArgsConstructor
public class PaymentPersistenceAdapter implements PaymentPersistenceGateway {

    private final PaymentJpaRepository paymentJpaRepository;
    private final PaymentPersistenceMapper mapper;

    @Override
    public Payment save(final Payment payment) {
        final PaymentJpaEntity entity = paymentJpaRepository.findById(payment.getId().getValue())
            .map(managed -> {
                mapper.apply(payment, managed);
                return managed;
            })
            .orElseGet(() -> mapper.from(payment));
        paymentJpaRepository.save(entity);
        return payment;
    }

    @Override
    public Optional<Payment> findById(final PaymentId id) {
        return paymentJpaRepository.findById(id.getValue()).map(mapper::toDomain);
    }

    @Override
    public Optional<Payment> findByOrderId(final UUID orderId) {
        return paymentJpaRepository.findByOrderId(orderId).map(mapper::toDomain);
    }

    @Override
    public boolean existsByOrderId(final UUID orderId) {
        return paymentJpaRepository.existsByOrderId(orderId);
    }
}
