package com.pizzify.notification.infrastructure.config;

import com.pizzify.notification.domain.gateway.CustomerLookupGateway;
import com.pizzify.notification.domain.gateway.NotificationPersistenceGateway;
import com.pizzify.notification.domain.gateway.OrderLookupGateway;
import com.pizzify.notification.domain.service.NotificationMessageFactory;
import com.pizzify.notification.domain.service.NotificationUniquenessService;
import com.pizzify.notification.domain.service.RecipientResolutionService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class NotificationDomainServiceConfig {

    @Bean
    public NotificationMessageFactory notificationMessageFactory() {
        return new NotificationMessageFactory();
    }

    @Bean
    public RecipientResolutionService recipientResolutionService(
        final OrderLookupGateway orderLookup,
        final CustomerLookupGateway customerLookup) {
        return new RecipientResolutionService(orderLookup, customerLookup);
    }

    @Bean
    public NotificationUniquenessService notificationUniquenessService(final NotificationPersistenceGateway persistence) {
        return new NotificationUniquenessService(persistence);
    }
}
