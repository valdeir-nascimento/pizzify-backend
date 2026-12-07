package com.pizzify.payment.infrastructure.config;

import com.pizzify.payment.domain.gateway.CouponDiscountGateway;
import com.pizzify.payment.domain.gateway.OrderLookupGateway;
import com.pizzify.payment.domain.gateway.PaymentPersistenceGateway;
import com.pizzify.payment.domain.service.ChargeResolutionService;
import com.pizzify.payment.domain.service.PaymentUniquenessService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PaymentDomainServiceConfig {

    @Bean
    public ChargeResolutionService chargeResolutionService(
        final OrderLookupGateway orderLookup,
        final CouponDiscountGateway couponDiscount) {
        return new ChargeResolutionService(orderLookup, couponDiscount);
    }

    @Bean
    public PaymentUniquenessService paymentUniquenessService(final PaymentPersistenceGateway persistence) {
        return new PaymentUniquenessService(persistence);
    }
}
