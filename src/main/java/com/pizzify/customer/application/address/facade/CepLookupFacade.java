package com.pizzify.customer.application.address.facade;

import com.pizzify.customer.application.address.lookup.CepLookupResponse;
import com.pizzify.customer.application.address.lookup.LookupAddressByCepQuery;
import com.pizzify.shared.application.Result;

public interface CepLookupFacade {
    Result<CepLookupResponse> lookupByCep(LookupAddressByCepQuery query);
}
