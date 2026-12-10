package com.pizzify.promotion.presentation.coupon.openapi;

final class CouponOpenApiExamples {

    private CouponOpenApiExamples() {
    }

    static final String SUCCESS_COUPON = """
        {
          "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
          "code": "PIZZA10",
          "description": "10% de desconto nas pizzas",
          "discountType": "PERCENTAGE",
          "discountValue": 10,
          "validFrom": "2026-12-01T00:00:00Z",
          "validUntil": "2027-01-31T23:59:59Z",
          "minimumOrderTotal": 50.00,
          "usageLimit": 100,
          "usageCount": 0,
          "active": true,
          "createdAt": "2026-12-09T20:30:00Z",
          "updatedAt": "2026-12-09T20:30:00Z"
        }""";

    static final String SUCCESS_APPLY = """
        {
          "applicationId": "9c1f2b40-2d1e-4d8a-9b6c-1a2b3c4d5e6f",
          "couponCode": "PIZZA10",
          "orderId": "7d2e3f41-5a6b-4c7d-8e9f-0a1b2c3d4e5f",
          "orderTotal": 80.00,
          "discountAmount": 8.00,
          "finalTotal": 72.00,
          "appliedAt": "2026-12-09T20:35:00Z"
        }""";

    static final String PROBLEM_VALIDATION = """
        {
          "title": "Unprocessable Entity",
          "status": 422,
          "detail": "Dados inválidos.",
          "path": "/api/v1/coupons",
          "errors": [ { "field": "discountValue", "message": "O valor do desconto deve ser positivo." } ]
        }""";

    static final String PROBLEM_COUPON_INELIGIBLE = """
        {
          "title": "Unprocessable Entity",
          "status": 422,
          "detail": "O cupom está inativo ou fora da validade.",
          "path": "/api/v1/coupons/apply"
        }""";

    static final String PROBLEM_COUPON_NOT_FOUND = """
        {
          "title": "Not Found",
          "status": 404,
          "detail": "Cupom não encontrado.",
          "path": "/api/v1/coupons/3fa85f64-5717-4562-b3fc-2c963f66afa6"
        }""";

    static final String PROBLEM_ORDER_NOT_FOUND = """
        {
          "title": "Not Found",
          "status": 404,
          "detail": "Pedido não encontrado.",
          "path": "/api/v1/coupons/apply"
        }""";

    static final String PROBLEM_CODE_ALREADY_EXISTS = """
        {
          "title": "Conflict",
          "status": 409,
          "detail": "Já existe um cupom com esse código.",
          "path": "/api/v1/coupons"
        }""";

    static final String PROBLEM_ORDER_NOT_RECEIVED = """
        {
          "title": "Conflict",
          "status": 409,
          "detail": "O pedido não está no status 'recebido'.",
          "path": "/api/v1/coupons/apply"
        }""";

    static final String PROBLEM_APPLICATION_DUPLICATE = """
        {
          "title": "Conflict",
          "status": 409,
          "detail": "Este pedido já tem um cupom aplicado.",
          "path": "/api/v1/coupons/apply"
        }""";

    static final String PROBLEM_ALREADY_INACTIVE = """
        {
          "title": "Conflict",
          "status": 409,
          "detail": "O cupom já está inativo.",
          "path": "/api/v1/coupons/3fa85f64-5717-4562-b3fc-2c963f66afa6/deactivate"
        }""";

    static final String PAGE_COUPONS = """
        {
          "content": [
            {
              "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
              "code": "PIZZA10",
              "description": "10% de desconto nas pizzas",
              "discountType": "PERCENTAGE",
              "discountValue": 10,
              "validFrom": "2026-12-01T00:00:00Z",
              "validUntil": "2027-01-31T23:59:59Z",
              "minimumOrderTotal": 50.00,
              "usageLimit": 100,
              "usageCount": 0,
              "active": true,
              "createdAt": "2026-12-09T20:30:00Z",
              "updatedAt": "2026-12-09T20:30:00Z"
            }
          ],
          "metadata": { "page": 0, "size": 20, "totalElements": 1, "totalPages": 1 }
        }""";
}
