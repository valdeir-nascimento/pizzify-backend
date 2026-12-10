package com.pizzify.delivery.presentation.courier.openapi;

final class CourierOpenApiExamples {

    private CourierOpenApiExamples() {
    }

    static final String SUCCESS_COURIER = """
        {
          "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
          "name": "João da Silva",
          "phone": "+55 11 98888-7777",
          "active": true
        }""";

    static final String SUCCESS_COURIER_INACTIVE = """
        {
          "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
          "name": "João da Silva",
          "phone": "+55 11 98888-7777",
          "active": false
        }""";

    static final String PROBLEM_VALIDATION = """
        {
          "title": "Unprocessable Entity",
          "status": 422,
          "detail": "Dados inválidos.",
          "path": "/api/v1/couriers",
          "errors": [ { "field": "name", "message": "O nome do entregador é obrigatório." } ]
        }""";

    static final String PROBLEM_NOT_FOUND = """
        {
          "title": "Not Found",
          "status": 404,
          "detail": "Entregador não encontrado.",
          "path": "/api/v1/couriers/3fa85f64-5717-4562-b3fc-2c963f66afa6"
        }""";

    static final String PAGE_COURIERS = """
        {
          "content": [
            {
              "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
              "name": "João da Silva",
              "phone": "+55 11 98888-7777",
              "active": true
            }
          ],
          "metadata": { "page": 0, "size": 20, "totalElements": 1, "totalPages": 1 }
        }""";
}
