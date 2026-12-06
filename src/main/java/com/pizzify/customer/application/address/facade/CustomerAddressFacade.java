package com.pizzify.customer.application.address.facade;

import com.pizzify.customer.application.address.add.AddAddressCommand;
import com.pizzify.customer.application.address.retrieve.get.GetAddressQuery;
import com.pizzify.customer.application.address.retrieve.list.ListAddressesQuery;
import com.pizzify.customer.application.address.lookup.CepLookupResponse;
import com.pizzify.customer.application.address.lookup.LookupAddressByCepQuery;
import com.pizzify.customer.application.address.remove.RemoveAddressCommand;
import com.pizzify.customer.application.address.setdefault.SetDefaultAddressCommand;
import com.pizzify.customer.application.address.update.UpdateAddressCommand;
import com.pizzify.customer.application.common.AddressResponse;
import com.pizzify.shared.application.Result;

import java.util.List;

public interface CustomerAddressFacade {

    Result<AddressResponse> add(AddAddressCommand command);

    Result<AddressResponse> update(UpdateAddressCommand command);

    Result<Void> remove(RemoveAddressCommand command);

    Result<AddressResponse> setDefault(SetDefaultAddressCommand command);

    Result<List<AddressResponse>> list(ListAddressesQuery query);

    Result<AddressResponse> get(GetAddressQuery query);

    Result<CepLookupResponse> lookupByCep(LookupAddressByCepQuery query);
}
