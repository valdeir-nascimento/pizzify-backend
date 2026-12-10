package com.pizzify.customer.presentation.address.openapi;

final class CepLookupOpenApiExamples {

    private CepLookupOpenApiExamples() {
    }

    static final String SUCCESS_CEP = """
        {
          "cep": "01001-000",
          "street": "Praça da Sé",
          "district": "Sé",
          "city": "São Paulo",
          "state": "SP"
        }""";

    static final String PROBLEM_INVALID_CEP = """
        {
          "title": "Unprocessable Entity",
          "status": 422,
          "detail": "CEP inválido. Informe 8 dígitos.",
          "path": "/api/v1/cep/abc"
        }""";

    static final String PROBLEM_CEP_NOT_FOUND = """
        {
          "title": "Not Found",
          "status": 404,
          "detail": "CEP não encontrado.",
          "path": "/api/v1/cep/99999999"
        }""";

    static final String PROBLEM_UNAVAILABLE = """
        {
          "title": "Service Unavailable",
          "status": 503,
          "detail": "Preenchimento automático temporariamente indisponível. Preencha o endereço manualmente.",
          "path": "/api/v1/cep/01001000"
        }""";
}
