package com.pizzify.customer.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.pizzify.customer.domain.gateway.CustomerUniquenessGateway;
import com.pizzify.customer.domain.service.CustomerUniquenessService;

@Configuration
public class CustomerDomainServiceConfig {

    @Bean
    public CustomerUniquenessService customerUniqueness(final CustomerUniquenessGateway customerUniquenessGateway) {
        return new CustomerUniquenessService(customerUniquenessGateway);
    }
}
