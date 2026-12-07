package com.pizzify.promotion.infrastructure.config;

import com.pizzify.promotion.domain.gateway.CouponApplicationGateway;
import com.pizzify.promotion.domain.gateway.CouponPersistenceGateway;
import com.pizzify.promotion.domain.gateway.OrderLookupGateway;
import com.pizzify.promotion.domain.service.CouponUniquenessService;
import com.pizzify.promotion.domain.service.OrderLookupService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PromotionDomainServiceConfig {

    @Bean
    public CouponUniquenessService couponUniquenessService(
        final CouponPersistenceGateway couponPersistence,
        final CouponApplicationGateway couponApplications
    ) {
        return new CouponUniquenessService(couponPersistence, couponApplications);
    }

    // Nome de bean explícito para não colidir com o bean homônimo do kitchen (ambos seriam
    // "orderLookupService"); a injeção do serviço nos use cases é por tipo.
    @Bean("promotionOrderLookupService")
    public OrderLookupService orderLookupService(final OrderLookupGateway orderLookupGateway) {
        return new OrderLookupService(orderLookupGateway);
    }
}
