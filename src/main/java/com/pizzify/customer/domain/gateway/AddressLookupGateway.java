package com.pizzify.customer.domain.gateway;

import com.pizzify.customer.domain.valueobject.Cep;
import com.pizzify.customer.domain.valueobject.CepLookupResult;

public interface AddressLookupGateway {
    CepLookupResult lookup(Cep cep);
}
