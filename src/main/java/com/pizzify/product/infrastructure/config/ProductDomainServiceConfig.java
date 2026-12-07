package com.pizzify.product.infrastructure.config;

import com.pizzify.product.domain.gateway.CategoryStateGateway;
import com.pizzify.product.domain.gateway.CategoryUniquenessGateway;
import com.pizzify.product.domain.gateway.ProductUniquenessGateway;
import com.pizzify.product.domain.gateway.ProductsInCategoryGateway;
import com.pizzify.product.domain.service.CategoryDeactivationService;
import com.pizzify.product.domain.service.CategoryUniquenessService;
import com.pizzify.product.domain.service.CategoryUsabilityService;
import com.pizzify.product.domain.service.ProductUniquenessService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ProductDomainServiceConfig {

    @Bean
    public CategoryUniquenessService categoryUniquenessService(final CategoryUniquenessGateway gateway) {
        return new CategoryUniquenessService(gateway);
    }

    @Bean
    public CategoryDeactivationService categoryDeactivationService(final ProductsInCategoryGateway gateway) {
        return new CategoryDeactivationService(gateway);
    }

    @Bean
    public ProductUniquenessService productUniquenessService(final ProductUniquenessGateway gateway) {
        return new ProductUniquenessService(gateway);
    }

    @Bean
    public CategoryUsabilityService categoryUsabilityService(final CategoryStateGateway gateway) {
        return new CategoryUsabilityService(gateway);
    }
}
