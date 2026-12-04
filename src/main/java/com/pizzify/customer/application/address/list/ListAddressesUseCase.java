package com.pizzify.customer.application.address.list;

import com.pizzify.customer.application.common.AddressResponse;
import com.pizzify.shared.application.QueryUseCase;

import java.util.List;

public interface ListAddressesUseCase extends QueryUseCase<ListAddressesQuery, List<AddressResponse>> {
}
