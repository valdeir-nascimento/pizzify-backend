package com.pizzify.promotion.application.facade;

import com.pizzify.promotion.application.apply.ApplyCouponCommand;
import com.pizzify.promotion.application.common.ApplyCouponResponse;
import com.pizzify.promotion.application.common.CouponResponse;
import com.pizzify.promotion.application.create.CreateCouponCommand;
import com.pizzify.promotion.application.deactivate.DeactivateCouponCommand;
import com.pizzify.promotion.application.retrieve.get.GetCouponByIdQuery;
import com.pizzify.promotion.application.retrieve.get.GetCouponByCodeQuery;
import com.pizzify.promotion.application.retrieve.list.ListCouponsQuery;
import com.pizzify.promotion.application.update.UpdateCouponCommand;
import com.pizzify.shared.application.PageResult;
import com.pizzify.shared.application.Result;

/**
 * Porta pública do contexto Promoções. Convenção do projeto: a porta única de cada contexto é o
 * {@code <Contexto>Facade} em {@code application.facade}. Começa com o cadastro (US1) e é estendida
 * pelas demais histórias (aplicar/consultar/listar/atualizar/desativar).
 *
 * <p>Compõe (ISP) as portas estreitas {@link PromotionReportingFacade} ({@code findApplications}),
 * publicada ao contexto {@code reporting} (008), e {@link PromotionLookupFacade}
 * ({@code findApplicationByOrder}), publicada ao contexto {@code payment} (010); consumidores externos
 * dependem apenas da porta estreita, nunca desta.
 */
public interface PromotionFacade extends PromotionReportingFacade, PromotionLookupFacade {

    Result<CouponResponse> create(CreateCouponCommand command);

    Result<ApplyCouponResponse> apply(ApplyCouponCommand command);

    Result<CouponResponse> getById(GetCouponByIdQuery query);

    Result<CouponResponse> getByCode(GetCouponByCodeQuery query);

    Result<PageResult<CouponResponse>> list(ListCouponsQuery query);

    Result<CouponResponse> update(UpdateCouponCommand command);

    Result<CouponResponse> deactivate(DeactivateCouponCommand command);
}
