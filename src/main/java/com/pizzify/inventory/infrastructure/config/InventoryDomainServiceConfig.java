package com.pizzify.inventory.infrastructure.config;

import com.pizzify.inventory.domain.gateway.ProductExistenceGateway;
import com.pizzify.inventory.domain.gateway.StockItemPersistenceGateway;
import com.pizzify.inventory.domain.service.OrderConsumptionService;
import com.pizzify.inventory.domain.service.RecipeDefinitionService;
import com.pizzify.inventory.domain.service.StockItemUniquenessService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InventoryDomainServiceConfig {

    @Bean
    public StockItemUniquenessService stockItemUniquenessService(final StockItemPersistenceGateway persistence) {
        return new StockItemUniquenessService(persistence);
    }

    @Bean
    public RecipeDefinitionService recipeDefinitionService(
        final ProductExistenceGateway productExistence,
        final StockItemPersistenceGateway stockItemPersistence) {
        return new RecipeDefinitionService(productExistence, stockItemPersistence);
    }

    @Bean
    public OrderConsumptionService orderConsumptionService() {
        return new OrderConsumptionService();
    }
}
