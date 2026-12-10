package com.pizzify.reporting.presentation.report;

import com.pizzify.reporting.presentation.report.openapi.ReportControllerOpenApi;
import com.pizzify.reporting.application.coupons.GetCouponUsageReportQuery;
import com.pizzify.reporting.application.facade.ReportingFacade;
import com.pizzify.reporting.application.production.GetKitchenProductionReportQuery;
import com.pizzify.reporting.application.products.GetTopProductsQuery;
import com.pizzify.reporting.application.sales.GetSalesReportQuery;
import com.pizzify.reporting.domain.enums.ProductSortBy;
import com.pizzify.shared.presentation.ResponseFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController implements ReportControllerOpenApi {

    private final ReportingFacade reportingFacade;

    @Override
    @GetMapping("/sales")
    public ResponseEntity<Object> sales(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) final Instant from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) final Instant to) {
        return ResponseFactory.ok(reportingFacade.sales(new GetSalesReportQuery(from, to)));
    }

    @Override
    @GetMapping("/top-products")
    public ResponseEntity<Object> topProducts(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) final Instant from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) final Instant to,
        @RequestParam(required = false, defaultValue = "quantity") final String sortBy,
        @RequestParam(required = false) final Integer limit) {
        final ProductSortBy criterion = "revenue".equalsIgnoreCase(sortBy)
            ? ProductSortBy.REVENUE
            : ProductSortBy.QUANTITY;
        return ResponseFactory.ok(reportingFacade.topProducts(new GetTopProductsQuery(from, to, criterion, limit)));
    }

    @Override
    @GetMapping("/coupon-usage")
    public ResponseEntity<Object> couponUsage(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) final Instant from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) final Instant to) {
        return ResponseFactory.ok(reportingFacade.couponUsage(new GetCouponUsageReportQuery(from, to)));
    }

    @Override
    @GetMapping("/kitchen-production")
    public ResponseEntity<Object> kitchenProduction(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) final Instant from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) final Instant to) {
        return ResponseFactory.ok(reportingFacade.kitchenProduction(new GetKitchenProductionReportQuery(from, to)));
    }
}
