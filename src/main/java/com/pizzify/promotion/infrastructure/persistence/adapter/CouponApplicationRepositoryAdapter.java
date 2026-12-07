package com.pizzify.promotion.infrastructure.persistence.adapter;

import com.pizzify.promotion.domain.aggregate.CouponApplication;
import com.pizzify.promotion.domain.gateway.CouponApplicationGateway;
import com.pizzify.promotion.domain.gateway.CouponApplicationQueryGateway;
import com.pizzify.promotion.domain.gateway.view.CouponUsageRow;
import com.pizzify.promotion.infrastructure.persistence.entity.CouponApplicationJpaEntity;
import com.pizzify.promotion.infrastructure.persistence.mapper.CouponApplicationPersistenceMapper;
import com.pizzify.promotion.infrastructure.persistence.repository.CouponApplicationJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class CouponApplicationRepositoryAdapter implements CouponApplicationGateway, CouponApplicationQueryGateway {

    private final CouponApplicationJpaRepository couponApplicationJpaRepository;
    private final CouponApplicationPersistenceMapper mapper;

    @Override
    public CouponApplication save(final CouponApplication application) {
        try {
            // saveAndFlush força o INSERT agora, para que a violação do índice único order_id (corrida)
            // apareça aqui e seja traduzida — e não só no commit da transação.
            couponApplicationJpaRepository.saveAndFlush(mapper.from(application));
        } catch (final DataIntegrityViolationException ex) {
            // Backstop de concorrência: duas aplicações simultâneas ao mesmo pedido. Traduz para o
            // 409 concurrent_modification já tratado pelo GlobalExceptionHandler, sem tocar o shared
            // (PROMO-CONC-001).
            throw new ObjectOptimisticLockingFailureException(CouponApplicationJpaEntity.class, application.getId().getValue(), ex);
        }
        return application;
    }

    @Override
    public boolean existsByOrderId(final UUID orderId) {
        return couponApplicationJpaRepository.existsByOrderId(orderId);
    }

    @Override
    public List<CouponUsageRow> findAppliedBetween(final Instant from, final Instant to) {
        return couponApplicationJpaRepository.findAppliedBetween(from, to);
    }

    @Override
    public Optional<CouponUsageRow> findByOrderId(final UUID orderId) {
        return couponApplicationJpaRepository.findRowByOrderId(orderId);
    }
}
