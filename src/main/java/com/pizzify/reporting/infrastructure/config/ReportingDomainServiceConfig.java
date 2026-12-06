package com.pizzify.reporting.infrastructure.config;

import com.pizzify.reporting.domain.service.CouponUsageCalculator;
import com.pizzify.reporting.domain.service.KitchenProductionCalculator;
import com.pizzify.reporting.domain.service.ProductRankingCalculator;
import com.pizzify.reporting.domain.service.SalesReportCalculator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ReportingDomainServiceConfig {

    @Bean
    public SalesReportCalculator salesReportCalculator() {
        return new SalesReportCalculator();
    }

    @Bean
    public ProductRankingCalculator productRankingCalculator() {
        return new ProductRankingCalculator();
    }

    @Bean
    public CouponUsageCalculator couponUsageCalculator() {
        return new CouponUsageCalculator();
    }

    @Bean
    public KitchenProductionCalculator kitchenProductionCalculator() {
        return new KitchenProductionCalculator();
    }
}
