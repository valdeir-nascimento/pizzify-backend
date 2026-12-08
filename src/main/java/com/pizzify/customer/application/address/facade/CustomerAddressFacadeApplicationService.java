package com.pizzify.customer.application.address.facade;

import com.pizzify.customer.application.address.add.AddAddressCommand;
import com.pizzify.customer.application.address.add.AddAddressUseCase;
import com.pizzify.customer.application.address.retrieve.get.GetAddressQuery;
import com.pizzify.customer.application.address.retrieve.get.GetAddressUseCase;
import com.pizzify.customer.application.address.retrieve.list.ListAddressesQuery;
import com.pizzify.customer.application.address.retrieve.list.ListAddressesUseCase;
import com.pizzify.customer.application.address.lookup.CepLookupResponse;
import com.pizzify.customer.application.address.lookup.LookupAddressByCepQuery;
import com.pizzify.customer.application.address.lookup.LookupAddressByCepUseCase;
import com.pizzify.customer.application.address.remove.RemoveAddressCommand;
import com.pizzify.customer.application.address.remove.RemoveAddressUseCase;
import com.pizzify.customer.application.address.setdefault.SetDefaultAddressCommand;
import com.pizzify.customer.application.address.setdefault.SetDefaultAddressUseCase;
import com.pizzify.customer.application.address.update.UpdateAddressCommand;
import com.pizzify.customer.application.address.update.UpdateAddressUseCase;
import com.pizzify.customer.application.common.AddressResponse;
import com.pizzify.shared.application.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerAddressFacadeApplicationService implements CustomerAddressFacade, CepLookupFacade {

    private final AddAddressUseCase addAddressUseCase;
    private final UpdateAddressUseCase updateAddressUseCase;
    private final RemoveAddressUseCase removeAddressUseCase;
    private final SetDefaultAddressUseCase setDefaultAddressUseCase;
    private final ListAddressesUseCase listAddressesUseCase;
    private final GetAddressUseCase getAddressUseCase;
    private final LookupAddressByCepUseCase lookupAddressByCepUseCase;

    @Override
    public Result<AddressResponse> add(AddAddressCommand command) {
        return addAddressUseCase.execute(command);
    }

    @Override
    public Result<AddressResponse> update(UpdateAddressCommand command) {
        return updateAddressUseCase.execute(command);
    }

    @Override
    public Result<Void> remove(RemoveAddressCommand command) {
        return removeAddressUseCase.execute(command);
    }

    @Override
    public Result<AddressResponse> setDefault(SetDefaultAddressCommand command) {
        return setDefaultAddressUseCase.execute(command);
    }

    @Override
    public Result<List<AddressResponse>> list(ListAddressesQuery query) {
        return listAddressesUseCase.execute(query);
    }

    @Override
    public Result<AddressResponse> get(GetAddressQuery query) {
        return getAddressUseCase.execute(query);
    }

    @Override
    public Result<CepLookupResponse> lookupByCep(LookupAddressByCepQuery query) {
        return lookupAddressByCepUseCase.execute(query);
    }
}
