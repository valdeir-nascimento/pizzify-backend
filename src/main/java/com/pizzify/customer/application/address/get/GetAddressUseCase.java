package com.pizzify.customer.application.address.get;

import com.pizzify.customer.application.common.AddressResponse;
import com.pizzify.shared.application.QueryUseCase;

public interface GetAddressUseCase extends QueryUseCase<GetAddressQuery, AddressResponse> {
}
