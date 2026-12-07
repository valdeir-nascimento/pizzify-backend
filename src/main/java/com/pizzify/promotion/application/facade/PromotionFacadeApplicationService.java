package com.pizzify.promotion.application.facade;

import com.pizzify.promotion.application.apply.ApplyCouponCommand;
import com.pizzify.promotion.application.apply.ApplyCouponUseCase;
import com.pizzify.promotion.application.common.ApplyCouponResponse;
import com.pizzify.promotion.application.common.CouponApplicationView;
import com.pizzify.promotion.application.common.CouponResponse;
import com.pizzify.promotion.application.create.CreateCouponCommand;
import com.pizzify.promotion.application.create.CreateCouponUseCase;
import com.pizzify.promotion.application.deactivate.DeactivateCouponCommand;
import com.pizzify.promotion.application.deactivate.DeactivateCouponUseCase;
import com.pizzify.promotion.application.retrieve.get.GetCouponByIdQuery;
import com.pizzify.promotion.application.retrieve.get.GetCouponByIdUseCase;
import com.pizzify.promotion.application.retrieve.get.GetCouponByCodeQuery;
import com.pizzify.promotion.application.retrieve.get.GetCouponByCodeUseCase;
import com.pizzify.promotion.application.retrieve.list.ListCouponsQuery;
import com.pizzify.promotion.application.retrieve.list.ListCouponsUseCase;
import com.pizzify.promotion.application.update.UpdateCouponCommand;
import com.pizzify.promotion.application.update.UpdateCouponUseCase;
import com.pizzify.promotion.domain.gateway.CouponApplicationQueryGateway;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PromotionFacadeApplicationService implements PromotionFacade {

    private final CreateCouponUseCase createCouponUseCase;
    private final ApplyCouponUseCase applyCouponUseCase;
    private final GetCouponByIdUseCase getCouponByIdUseCase;
    private final GetCouponByCodeUseCase getCouponByCodeUseCase;
    private final ListCouponsUseCase listCouponsUseCase;
    private final UpdateCouponUseCase updateCouponUseCase;
    private final DeactivateCouponUseCase deactivateCouponUseCase;
    private final CouponApplicationQueryGateway couponApplicationQueryGateway;

    @Override
    public Result<CouponResponse> create(final CreateCouponCommand command) {
        return createCouponUseCase.execute(command);
    }

    @Override
    public Result<ApplyCouponResponse> apply(final ApplyCouponCommand command) {
        return applyCouponUseCase.execute(command);
    }

    @Override
    public Result<CouponResponse> getById(final GetCouponByIdQuery query) {
        return getCouponByIdUseCase.execute(query);
    }

    @Override
    public Result<CouponResponse> getByCode(final GetCouponByCodeQuery query) {
        return getCouponByCodeUseCase.execute(query);
    }

    @Override
    public Result<PageResult<CouponResponse>> list(final ListCouponsQuery query) {
        return listCouponsUseCase.execute(query);
    }

    @Override
    public Result<CouponResponse> update(final UpdateCouponCommand command) {
        return updateCouponUseCase.execute(command);
    }

    @Override
    public Result<CouponResponse> deactivate(final DeactivateCouponCommand command) {
        return deactivateCouponUseCase.execute(command);
    }

    /**
     * Porta de leitura publicada ao contexto {@code reporting} (008). Lê as aplicações de cupom do
     * período (já com o código do cupom) sob transação somente-leitura e traduz para a view estreita
     * {@link CouponApplicationView}.
     */
    @Override
    @Transactional(readOnly = true)
    public List<CouponApplicationView> findApplications(final Instant from, final Instant to) {
        return couponApplicationQueryGateway.findAppliedBetween(from, to).stream()
            .map(CouponApplicationView::from)
            .toList();
    }

    /**
     * Porta de leitura publicada ao contexto {@code payment} (010, PAY-INTEG-002). Lê a aplicação de cupom
     * do pedido (já com o código do cupom) sob transação somente-leitura e traduz para a view estreita
     * {@link CouponApplicationView}; vazio quando o pedido não tem cupom.
     */
    @Override
    @Transactional(readOnly = true)
    public Optional<CouponApplicationView> findApplicationByOrder(final UUID orderId) {
        return couponApplicationQueryGateway.findByOrderId(orderId).map(CouponApplicationView::from);
    }
}
