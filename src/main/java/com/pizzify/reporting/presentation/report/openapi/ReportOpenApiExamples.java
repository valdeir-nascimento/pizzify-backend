package com.pizzify.reporting.presentation.report.openapi;

final class ReportOpenApiExamples {

    private ReportOpenApiExamples() {
    }

    static final String SUCCESS_SALES = """
        {
          "from": "2026-12-01T00:00:00Z",
          "to": "2026-12-31T23:59:59Z",
          "grossRevenue": 12500.00,
          "totalDiscount": 850.00,
          "netRevenue": 11650.00,
          "orderCount": 240,
          "averageTicket": 52.08
        }""";

    static final String SUCCESS_TOP_PRODUCTS = """
        {
          "from": "2026-12-01T00:00:00Z",
          "to": "2026-12-31T23:59:59Z",
          "sortBy": "quantity",
          "limit": 10,
          "items": [
            {
              "productId": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
              "productName": "Pizza Margherita",
              "totalQuantity": 320,
              "totalRevenue": 15040.00
            },
            {
              "productId": "9c1f2b40-2d1e-4d8a-9b6c-1a2b3c4d5e6f",
              "productName": "Pizza Calabresa",
              "totalQuantity": 280,
              "totalRevenue": 13160.00
            }
          ]
        }""";

    static final String SUCCESS_COUPON_USAGE = """
        {
          "from": "2026-12-01T00:00:00Z",
          "to": "2026-12-31T23:59:59Z",
          "ordersWithCoupon": 64,
          "totalDiscount": 850.00,
          "byCoupon": [
            { "couponCode": "PIZZA10", "uses": 40, "totalDiscount": 520.00 },
            { "couponCode": "VERAO20", "uses": 24, "totalDiscount": 330.00 }
          ]
        }""";

    static final String SUCCESS_KITCHEN_PRODUCTION = """
        {
          "from": "2026-12-01T00:00:00Z",
          "to": "2026-12-31T23:59:59Z",
          "queued": 12,
          "inProgress": 5,
          "ready": 220,
          "cancelled": 8,
          "averageProductionMinutes": 18.4
        }""";

    static final String PROBLEM_INVALID_PERIOD = """
        {
          "title": "Unprocessable Entity",
          "status": 422,
          "detail": "Período inválido.",
          "path": "/api/v1/reports/sales",
          "errors": [ { "field": "to", "message": "A data final deve ser posterior à data inicial." } ]
        }""";
}
