package com.pizzify.kitchen.infrastructure.config;

import com.pizzify.kitchen.domain.gateway.KitchenTicketPersistenceGateway;
import com.pizzify.kitchen.domain.gateway.OrderLookupGateway;
import com.pizzify.kitchen.domain.service.OrderLookupService;
import com.pizzify.kitchen.domain.service.TicketUniquenessService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KitchenDomainServiceConfig {

    // Nome de bean explícito para não colidir com os beans homônimos do delivery e do promotion
    // (todos seriam "orderLookupService"); a injeção do serviço nos use cases é por tipo.
    @Bean("kitchenOrderLookupService")
    public OrderLookupService orderLookupService(final OrderLookupGateway gateway) {
        return new OrderLookupService(gateway);
    }

    @Bean
    public TicketUniquenessService ticketUniquenessService(final KitchenTicketPersistenceGateway gateway) {
        return new TicketUniquenessService(gateway);
    }
}
