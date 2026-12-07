package com.pizzify.order.infrastructure.config;

import com.pizzify.order.domain.gateway.CustomerLookupGateway;
import com.pizzify.order.domain.gateway.ProductLookupGateway;
import com.pizzify.order.domain.service.CustomerLookupService;
import com.pizzify.order.domain.service.ProductLookupService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrderDomainServiceConfig {

    @Bean
    public CustomerLookupService customerLookupService(final CustomerLookupGateway gateway) {
        return new CustomerLookupService(gateway);
    }

    @Bean
    public ProductLookupService productLookupService(final ProductLookupGateway gateway) {
        return new ProductLookupService(gateway);
    }
}
