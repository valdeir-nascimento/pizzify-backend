package com.pizzify.delivery.infrastructure.config;

import com.pizzify.delivery.domain.gateway.CourierPersistenceGateway;
import com.pizzify.delivery.domain.gateway.DeliveryPersistenceGateway;
import com.pizzify.delivery.domain.gateway.OrderLookupGateway;
import com.pizzify.delivery.domain.service.CourierAssignmentService;
import com.pizzify.delivery.domain.service.DeliveryUniquenessService;
import com.pizzify.delivery.domain.service.OrderLookupService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Fia os serviços de domínio do {@code delivery} (framework-free) como beans, como em
 * {@code KitchenDomainServiceConfig}. Mantém o domínio sem anotações do Spring.
 */
@Configuration
public class DeliveryDomainServiceConfig {

    // Nome de bean explícito para não colidir com os beans homônimos do kitchen e do promotion
    // (todos seriam "orderLookupService"); a injeção do serviço nos use cases é por tipo.
    @Bean("deliveryOrderLookupService")
    public OrderLookupService orderLookupService(final OrderLookupGateway gateway) {
        return new OrderLookupService(gateway);
    }

    @Bean
    public DeliveryUniquenessService deliveryUniquenessService(final DeliveryPersistenceGateway gateway) {
        return new DeliveryUniquenessService(gateway);
    }

    @Bean
    public CourierAssignmentService courierAssignmentService(final CourierPersistenceGateway gateway) {
        return new CourierAssignmentService(gateway);
    }
}
