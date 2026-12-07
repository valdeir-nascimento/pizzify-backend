package com.pizzify.payment.infrastructure.persistence.adapter;

import com.pizzify.payment.domain.aggregate.Payment;
import com.pizzify.payment.domain.enums.PaymentMethod;
import com.pizzify.payment.domain.enums.PaymentStatus;
import com.pizzify.payment.domain.gateway.PaymentQueryGateway;
import com.pizzify.payment.infrastructure.persistence.mapper.PaymentPersistenceMapper;
import com.pizzify.payment.infrastructure.persistence.repository.PaymentJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Lado de <b>leitura</b> de pagamentos: implementa {@link PaymentQueryGateway} (listagem paginada com filtros
 * opcionais por status e forma, ordenada por {@code registeredAt} desc). Segregado da persistência
 * ({@code PaymentPersistenceAdapter}) por responsabilidade (ISP/CQRS), espelhando {@code CustomerQueryAdapter}.
 */
@Repository
@RequiredArgsConstructor
public class PaymentQueryAdapter implements PaymentQueryGateway {

    private final PaymentJpaRepository paymentJpaRepository;
    private final PaymentPersistenceMapper mapper;

    @Override
    public List<Payment> findAll(final PaymentStatus status, final PaymentMethod method, final int page, final int size) {
        final PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "registeredAt"));
        return paymentJpaRepository.search(status, method, pageable).map(mapper::toDomain).getContent();
    }

    @Override
    public long count(final PaymentStatus status, final PaymentMethod method) {
        return paymentJpaRepository.countSearch(status, method);
    }
}
