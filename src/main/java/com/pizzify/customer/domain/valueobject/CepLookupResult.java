package com.pizzify.customer.domain.valueobject;

public sealed interface CepLookupResult permits CepLookupResult.Found, CepLookupResult.NotFound, CepLookupResult.Unavailable {

    record Found(CepAddress address) implements CepLookupResult {
    }

    record NotFound() implements CepLookupResult {
    }

    record Unavailable() implements CepLookupResult {
    }
}
