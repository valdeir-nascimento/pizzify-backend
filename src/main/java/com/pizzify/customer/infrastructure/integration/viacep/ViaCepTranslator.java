package com.pizzify.customer.infrastructure.integration.viacep;

import com.pizzify.customer.domain.valueobject.CepLookupResult;
import org.springframework.stereotype.Component;

@Component
public class ViaCepTranslator {

    public CepLookupResult toLookupResult(final ViaCepResponse body) {
        if (body == null || body.isError() || body.hasNoUsableAddress()) {
            return new CepLookupResult.NotFound();
        }
        return new CepLookupResult.Found(body.toCepAddress());
    }
}
