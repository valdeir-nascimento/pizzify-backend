package com.pizzify.customer.presentation.address.openapi;


final class CustomerAddressOpenApiExamples {

    private CustomerAddressOpenApiExamples() {
    }

    static final String SUCCESS_ADDRESS = """
        {
          "id": "9c1f2a7e-4d3b-4c6a-8e2f-1b5c9d0e7a34",
          "street": "Rua das Flores",
          "number": "123",
          "complement": "Apto 45",
          "district": "Centro",
          "city": "São Paulo",
          "state": "SP",
          "zipCode": "01001-000",
          "default": true
        }""";

    static final String SUCCESS_ADDRESS_LIST = """
        [
          {
            "id": "9c1f2a7e-4d3b-4c6a-8e2f-1b5c9d0e7a34",
            "street": "Rua das Flores",
            "number": "123",
            "complement": "Apto 45",
            "district": "Centro",
            "city": "São Paulo",
            "state": "SP",
            "zipCode": "01001-000",
            "default": true
          },
          {
            "id": "2d7a5b90-8e1c-4f3a-9b2d-6c4e8f0a1b23",
            "street": "Av. Paulista",
            "number": "1000",
            "complement": null,
            "district": "Bela Vista",
            "city": "São Paulo",
            "state": "SP",
            "zipCode": "01310-100",
            "default": false
          }
        ]""";

    static final String PROBLEM_VALIDATION = """
        {
          "title": "Unprocessable Entity",
          "status": 422,
          "detail": "Dados inválidos.",
          "path": "/api/v1/customers/3fa85f64-5717-4562-b3fc-2c963f66afa6/addresses",
          "errors": [ { "field": "zipCode", "message": "O CEP é obrigatório." } ]
        }""";

    static final String PROBLEM_CUSTOMER_NOT_FOUND = """
        {
          "title": "Not Found",
          "status": 404,
          "detail": "Cliente não encontrado.",
          "path": "/api/v1/customers/3fa85f64-5717-4562-b3fc-2c963f66afa6/addresses"
        }""";

    static final String PROBLEM_ADDRESS_NOT_FOUND = """
        {
          "title": "Not Found",
          "status": 404,
          "detail": "Endereço não encontrado.",
          "path": "/api/v1/customers/3fa85f64-5717-4562-b3fc-2c963f66afa6/addresses/9c1f2a7e-4d3b-4c6a-8e2f-1b5c9d0e7a34"
        }""";

    static final String PROBLEM_LAST_REMAINING = """
        {
          "title": "Conflict",
          "status": 409,
          "detail": "Não é possível remover o único endereço do cliente.",
          "path": "/api/v1/customers/3fa85f64-5717-4562-b3fc-2c963f66afa6/addresses/9c1f2a7e-4d3b-4c6a-8e2f-1b5c9d0e7a34"
        }""";
}
